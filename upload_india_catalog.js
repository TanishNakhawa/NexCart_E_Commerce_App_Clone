const { initializeApp, cert } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const fs = require('fs');
const csv = require('csv-parser');

const serviceAccount = require('./serviceAccountKey.json');

// Initialize Firebase Admin
initializeApp({
  credential: cert(serviceAccount)
});

const db = getFirestore();

async function deleteCollection(db, collectionPath, batchSize) {
  const collectionRef = db.collection(collectionPath);
  const query = collectionRef.orderBy('__name__').limit(batchSize);

  return new Promise((resolve, reject) => {
    deleteQueryBatch(db, query, resolve).catch(reject);
  });
}

async function deleteQueryBatch(db, query, resolve) {
  const snapshot = await query.get();

  const batchSize = snapshot.size;
  if (batchSize === 0) {
    // When there are no documents left, we are done
    resolve();
    return;
  }

  const batch = db.batch();
  snapshot.docs.forEach((doc) => {
    batch.delete(doc.ref);
  });
  await batch.commit();

  // Recurse on the next process tick, to avoid
  // exploding the stack.
  process.nextTick(() => {
    deleteQueryBatch(db, query, resolve);
  });
}

async function uploadCatalog() {
  try {
    console.log('Deleting existing products collection...');
    await deleteCollection(db, 'products', 50);
    console.log('Old products deleted successfully.');

    const products = [];

    console.log('Reading CSV file...');
    fs.createReadStream('ecommerce_india_catalog.csv')
      .pipe(csv())
      .on('data', (row) => {
        try {
          const isYourProd = (row.is_your_product || '').toLowerCase() === 'true';
          const discountVal = parseFloat(row.discount_percent) || 0;
          const priceVal = parseFloat(row.price_in_rupees) || 0;
          const origPriceVal = parseFloat(row.original_price) || 0;
          
          const product = {
            id: row.product_id,
            product_id: row.product_id,
            product_name: row.product_name,
            name: row.product_name,
            category: row.category,
            original_price: origPriceVal,
            discount_percent: discountVal,
            discount: discountVal,
            price_in_rupees: priceVal,
            price: priceVal,
            description: row.description,
            rating: parseFloat(row.rating) || 4.5,
            is_your_product: isYourProd,
            image_url_1: row.image_url_1 || '',
            image_url_2: row.image_url_2 || '',
            image_url_3: row.image_url_3 || '',
            image_url_4: row.image_url_4 || '',
            image_url_5: row.image_url_5 || '',
            image: row.image_url_1 || '',
            images: [
              row.image_url_1,
              row.image_url_2,
              row.image_url_3,
              row.image_url_4,
              row.image_url_5
            ].filter(Boolean),
            total_reviews_count: parseInt(row.total_reviews_count) || 0,
          };

          // Parse reviews
          if (row.reviews_json) {
             // Some CSVs escape double quotes as "", csv-parser usually handles this, 
             // but if the string still has issues, we can try to fix it.
             let reviewsStr = row.reviews_json;
             
             // Check if it's wrapped in quotes and unwrap it
             if (reviewsStr.startsWith('"') && reviewsStr.endsWith('"')) {
                 reviewsStr = reviewsStr.slice(1, -1);
             }
             // Replace double quotes
             reviewsStr = reviewsStr.replace(/""/g, '"');
             
             try {
                product.reviews = JSON.parse(reviewsStr);
             } catch (err) {
                console.log(`Failed to parse reviews for product ${row.product_name}: `, err.message);
                product.reviews = [];
             }
          } else {
             product.reviews = [];
          }

          products.push(product);
        } catch (e) {
          console.error('Error parsing row:', e);
        }
      })
      .on('end', async () => {
        console.log(`CSV parsing completed. Uploading ${products.length} products to Firestore...`);
        // Batch writes are limited to 500 operations per batch
        let batch = db.batch();
        const productsCollection = db.collection('products');
        
        let count = 0;
        for (const prod of products) {
          const docRef = productsCollection.doc();
          batch.set(docRef, prod);
          count++;
          if (count % 400 === 0) {
             await batch.commit();
             batch = db.batch();
          }
        }

        if (count % 400 !== 0) {
           await batch.commit();
        }
        
        console.log('Successfully uploaded all new products!');
        process.exit(0);
      });

  } catch (error) {
    console.error('An error occurred:', error);
    process.exit(1);
  }
}

uploadCatalog();
