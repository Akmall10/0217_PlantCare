const db = require('../db');

async function getAll(req, res) {
    try {
        const { search } = req.query;
        let query = 'SELECT * FROM jenis_perawatan';
        let params = [];

        if (search) {
            query += ' WHERE nama ILIKE $1 OR deskripsi ILIKE $1';
            params.push(`%${search}%`);
        }
        query += ' ORDER BY nama ASC';

        const result = await db.query(query, params);
        return res.status(200).json({
            success: true,
            message: 'Daftar jenis perawatan berhasil diambil',
            data: result.rows
        });
    } catch (err) {
        console.error('Get jenis perawatan error:', err);
        return res.status(500).json({ success: false, message: 'Internal server error', data: null });
    }
}

module.exports = {
    getAll
};
