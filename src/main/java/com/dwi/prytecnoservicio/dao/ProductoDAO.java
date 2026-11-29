package com.dwi.prytecnoservicio.dao;

import com.dwi.prytecnoservicio.model.Producto;
import java.sql.SQLException;
import java.util.List;

public interface ProductoDAO {

    List<Producto> listar() throws SQLException;

    Producto buscarPorId(int idProducto);
    
    void guardar(Producto producto);
    
    void actualizar(Producto producto);
    
    void eliminar(int idProducto);
}
