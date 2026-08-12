const { initializeApp, cert } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const fs = require('fs');
const csv = require('csv-parser');
const path = require('path');

const SERVICE_ACCOUNT_PATH = path.join(__dirname, 'serviceAccountKey.json');
const CSV_FILE_PATH = path.join(__dirname, 'ecommerce_dummy_products.csv');

async function main() {
    if (!fs.existsSync(SERVICE_ACCOUNT_PATH)) {
        console.error(`[ERROR] Missing Service Account Key!`);
        process.exit(1);
    }

    if (!fs.existsSync(CSV_FILE_PATH)) {
        console.error(`[ERROR] Missing CSV file at ${CSV_FILE_PATH}`);
        process.exit(1);
    }

    const serviceAccount = require(SERVICE_ACCOUNT_PATH);

    initializeApp({
        credential: cert(serviceAccount)
    });

    const db = getFirestore();
    const productsRef = db.collection('products');
    
    console.log("Reading CSV and uploading to Firestore...");
    
    let successCount = 0;
    const promises = [];

    fs.createReadStream(CSV_FILE_PATH)
        .pipe(csv())
        .on('data', (row) => {
            // Build the product object, coercing numeric values
            const product = {
                id: row.product_id, // we can use this as both document ID and field
                name: row.product_name,
                category: row.category,
                price: parseFloat(row.price),
                description: row.description,
                image: row.image_url,
                discount: 0,
                rating: 4.5,
                isPopular: false,
                isDeal: false
            };
            
            // We use the product_id as the document ID for consistency
            const docPromise = productsRef.doc(product.id).set(product)
                .then(() => {
                    successCount++;
                    console.log(`Successfully uploaded: ${product.name}`);
                })
                .catch(err => {
                    console.error(`Failed to upload ${product.name}:`, err);
                });
                
            promises.push(docPromise);
        })
        .on('end', async () => {
            await Promise.all(promises);
            console.log(`\n🎉 Finished! Uploaded ${successCount} products to Firestore.`);
            process.exit(0);
        });
}

main().catch(console.error);
