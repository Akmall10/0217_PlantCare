const db = require('./db');
const bcrypt = require('bcrypt');
const fs = require('fs');
const path = require('path');

async function seedDatabase() {
    try {
        console.log('Running database schema and seeding...');
        const schemaSql = fs.readFileSync(path.join(__dirname, 'schema.sql'), 'utf8');
        await db.query(schemaSql);

        // Seed Admin user (AUTH-08)
        const adminEmail = 'admin@plantcare.com';
        const adminCheck = await db.query('SELECT * FROM users WHERE email = $1', [adminEmail]);
        if (adminCheck.rows.length === 0) {
            const hashedPassword = await bcrypt.hash('admin123', 10);
            await db.query(
                'INSERT INTO users (nama, email, password_hash, role) VALUES ($1, $2, $3, $4)',
                ['Administrator', adminEmail, hashedPassword, 'admin']
            );
            console.log('Admin user seeded: admin@plantcare.com');
        }

        console.log('Seeding completed.');
    } catch (err) {
        console.error('Error seeding database:', err);
    }
}

module.exports = seedDatabase;
