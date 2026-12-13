const db = require('../db');
const { todayWIB, adminReadOnly } = require('../utils/helpers');

async function getAll(req, res) {
    try {
        const { search, kategori_id } = req.query;
        const { userId, role } = req.user;

        let query = `
            SELECT t.*, k.nama AS kategori_nama, u.nama AS owner_nama
            FROM tanaman t
            JOIN kategori k ON t.kategori_id = k.id
            JOIN users u ON t.user_id = u.id
            WHERE 1=1
        `;
        let params = [];
        let paramIndex = 1;

        if (role !== 'admin') {
            query += ` AND t.user_id = $${paramIndex++}`;
            params.push(userId);
        }

        if (search) {
            query += ` AND (t.nama ILIKE $${paramIndex} OR t.nama_latin ILIKE $${paramIndex})`;
            params.push(`%${search}%`);
            paramIndex++;
        }

        if (kategori_id) {
            query += ` AND t.kategori_id = $${paramIndex++}`;
            params.push(kategori_id);
        }

        query += ' ORDER BY t.created_at DESC';

        const result = await db.query(query, params);
        return res.status(200).json({
            success: true,
            message: 'Daftar tanaman berhasil diambil',
            data: result.rows
        });
    } catch (err) {
        console.error('Get tanaman error:', err);
        return res.status(500).json({ success: false, message: 'Internal server error', data: null });
    }
}

async function getById(req, res) {
    try {
        const { id } = req.params;
        const { userId, role } = req.user;

        const query = `
            SELECT t.*, k.nama AS kategori_nama, k.kebutuhan_cahaya, u.nama AS owner_nama
            FROM tanaman t
            JOIN kategori k ON t.kategori_id = k.id
            JOIN users u ON t.user_id = u.id
            WHERE t.id = $1
        `;
        const result = await db.query(query, [id]);
        if (result.rows.length === 0) {
            return res.status(404).json({ success: false, message: 'Tanaman tidak ditemukan', data: null });
        }

        const tanaman = result.rows[0];
        if (role !== 'admin' && tanaman.user_id !== userId) {
            return res.status(403).json({ success: false, message: 'Akses ditolak. Anda tidak memiliki izin atas tanaman ini.', data: null });
        }

        // Ambil jadwal perawatan dan jurnal pertumbuhan terkait (TAN-03)
        const jadwalRes = await db.query(`
            SELECT j.*, jp.nama AS jenis_perawatan_nama, jp.satuan
            FROM jadwal_perawatan j
            JOIN jenis_perawatan jp ON j.jenis_perawatan_id = jp.id
            WHERE j.tanaman_id = $1
            ORDER BY j.tanggal_berikutnya ASC
        `, [id]);

        const jurnalRes = await db.query(`
            SELECT * FROM jurnal_pertumbuhan
            WHERE tanaman_id = $1
            ORDER BY tanggal DESC
        `, [id]);

        tanaman.jadwal = jadwalRes.rows;
        tanaman.jurnal = jurnalRes.rows;

        return res.status(200).json({
            success: true,
            message: 'Detail tanaman berhasil diambil',
            data: tanaman
        });
    } catch (err) {
        console.error('Get tanaman by id error:', err);
        return res.status(500).json({ success: false, message: 'Internal server error', data: null });
    }
}

module.exports = {
    getAll,
    getById
};
