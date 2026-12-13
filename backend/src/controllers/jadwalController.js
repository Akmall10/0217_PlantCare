const db = require('../db');
const { addDaysFromTodayWIB, adminReadOnly } = require('../utils/helpers');

async function getAll(req, res) {
    try {
        const { search, status } = req.query;
        const { userId, role } = req.user;

        let query = `
            SELECT j.*, t.nama AS tanaman_nama, t.user_id, jp.nama AS jenis_perawatan_nama, jp.satuan
            FROM jadwal_perawatan j
            JOIN tanaman t ON j.tanaman_id = t.id
            JOIN jenis_perawatan jp ON j.jenis_perawatan_id = jp.id
            WHERE 1=1
        `;
        let params = [];
        let paramIndex = 1;

        if (role !== 'admin') {
            query += ` AND t.user_id = $${paramIndex++}`;
            params.push(userId);
        }

        if (status) {
            query += ` AND j.status = $${paramIndex++}`;
            params.push(status);
        }

        if (search) {
            query += ` AND (t.nama ILIKE $${paramIndex} OR jp.nama ILIKE $${paramIndex})`;
            params.push(`%${search}%`);
            paramIndex++;
        }

        query += ' ORDER BY j.tanggal_berikutnya ASC';

        const result = await db.query(query, params);
        return res.status(200).json({
            success: true,
            message: 'Daftar jadwal perawatan berhasil diambil',
            data: result.rows
        });
    } catch (err) {
        console.error('Get jadwal error:', err);
        return res.status(500).json({ success: false, message: 'Internal server error', data: null });
    }
}

module.exports = {
    getAll
};
