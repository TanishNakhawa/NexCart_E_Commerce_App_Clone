const { initializeApp, cert } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');
const { getFirestore } = require('firebase-admin/firestore');
const fs = require('fs');

const serviceAccount = require('./serviceAccountKey.json');

initializeApp({
  credential: cert(serviceAccount)
});

const db = getFirestore();

async function updateUser() {
  const email = 'tanish.nakhawa_siot24@it.sce.edu.in';
  try {
    const userRecord = await getAuth().getUserByEmail(email);
    console.log(`Successfully fetched user data: ${userRecord.toJSON()}`);
    const uid = userRecord.uid;
    
    await db.collection('Users').doc(uid).set({
        name: 'Tanish',
        email: email
    }, { merge: true });
    
    console.log('Successfully updated user in Firestore!');
  } catch (error) {
    console.log('Error fetching user data:', error);
  }
}

updateUser();
