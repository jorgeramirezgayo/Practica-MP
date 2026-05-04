package dao;

import java.util.List;

public interface DAO<T> {
    /**
     * Inserta un nuevo registro en la base de datos
     * @return el ID del registro insertado
     */
    int insertar(T objeto) throws Exception;

    /**
     * Actualiza un registro existente
     */
    void actualizar(T objeto) throws Exception;

    /**
     * Elimina un registro por su ID
     */
    void eliminar(int id) throws Exception;

    /**
     * Obtiene un registro por su ID
     */
    T obtenerPorId(int id) throws Exception;

    /**
     * Obtiene todos los registros
     */
    List<T> obtenerTodos() throws Exception;
}
