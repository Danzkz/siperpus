package perpus.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak umum akses data (F5): dipakai ulang oleh AnggotaDao dan KoleksiDao. */
public interface Dao<T> {

    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(T data) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
