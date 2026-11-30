package rest;

import com.dwi.prytecnoservicio.dao.ProductoDAO;
import com.dwi.prytecnoservicio.factory.DAOFactory;
import com.dwi.prytecnoservicio.model.Producto;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)

public class ProductoResource {

    private static final Logger LOGGER
            = Logger.getLogger(ProductoResource.class.getName());

    private final ProductoDAO productoDAO = DAOFactory.crearProductoDAO();

    @GET
    public Response listar(
            @QueryParam("nombre") String nombre,
            @QueryParam("categoria") String categoria) {

        try {

            Integer idCategoria = null;

            if (categoria != null && !categoria.isBlank()) {

                try {
                    idCategoria = Integer.parseInt(categoria.trim());

                    if (idCategoria <= 0) {
                        return Response.status(Response.Status.BAD_REQUEST)
                                .entity(Map.of(
                                        "error", "El ID de categoría debe ser positivo."
                                ))
                                .build();
                    }

                } catch (NumberFormatException ex) {

                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity(Map.of(
                                    "error", "La categoría debe ser un número entero."
                            ))
                            .build();
                }
            }

            List<Producto> productos = productoDAO.listar();
            List<Producto> filtrados = new ArrayList<>();

            for (Producto producto : productos) {

                boolean coincideNombre
                        = nombre == null || nombre.isBlank()
                        || producto.getNombre().toLowerCase()
                                .contains(nombre.trim().toLowerCase());

                boolean coincideCategoria
                        = idCategoria == null
                        || (producto.getCategoria() != null
                        && producto.getCategoria().getIdCategoria() == idCategoria);

                if (coincideNombre && coincideCategoria) {
                    filtrados.add(producto);
                }
            }

            return Response.ok(filtrados).build();

        } catch (SQLException ex) {

            LOGGER.log(Level.SEVERE,
                    "Error al consultar productos mediante REST", ex);

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of(
                            "error", "No fue posible consultar los productos."
                    ))
                    .build();
        }
    }

    @POST
    public Response registrar(Producto producto) {

        //Si no hay nada
        if (producto == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "Debe proporcionar los datos del producto."
                    ))
                    .build();
        }

        //Comprobar si el nombre no esta vacio
        if (producto.getNombre() == null
                || producto.getNombre().isBlank()) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "El nombre del producto es obligatorio."
                    ))
                    .build();
        }

        String nombre = producto.getNombre().trim();

        //Para que el nombre no sea solo numeros
        if (!nombre.matches(".*\\p{L}.*")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "El nombre debe contener al menos una letra."
                    ))
                    .build();
        }

        //Validar el precio
        if (producto.getPrecio() == null || producto.getPrecio() <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "El precio debe ser mayor que cero."
                    ))
                    .build();
        }

        //Debe haber categoria
        if (producto.getCategoria() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "Debe seleccionar una categoría."
                    ))
                    .build();
        }

        productoDAO.guardar(producto);

        return Response.status(Response.Status.CREATED)
                .entity(producto)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(
            @PathParam("id") int id,
            Producto producto) {

        try {

            //Validar si el Id es mayor que 0
            if (id < 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of(
                                "error", "El ID debe ser un número positivo."
                        ))
                        .build();
            }

            //Buscar si hay un producto con ese valor
            Producto existente = productoDAO.buscarPorId(id);

            //Si no se encuentra nada o el producto esta deshabilitado
            if (existente == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of(
                                "error", "El producto no existe o está eliminado."
                        ))
                        .build();
            }

            //si no se pone ningun producto
            if (producto == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of(
                                "error", "Debe proporcionar los datos del producto."
                        ))
                        .build();
            }

            //si no completamos el nombre del producto
            if (producto.getNombre() == null
                    || producto.getNombre().isBlank()) {

                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of(
                                "error", "El nombre es obligatorio."
                        ))
                        .build();
            }

            String nombre = producto.getNombre().trim();

            //Para que el nombre no sea solo numeros
            if (!nombre.matches(".*\\p{L}.*")) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of(
                                "error", "El nombre debe contener al menos una letra."
                        ))
                        .build();
            }

            //Deber tener un precio
            if (producto.getPrecio() == null
                    || !Double.isFinite(producto.getPrecio())
                    || producto.getPrecio() <= 0) {

                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of(
                                "error", "El precio debe ser mayor que cero."
                        ))
                        .build();
            }

            //Si no ponemos categoria
            if (producto.getCategoria() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of(
                                "error", "Debe seleccionar una categoría."
                        ))
                        .build();
            }

            producto.setIdProducto(id);
            producto.setNombre(nombre);

            productoDAO.actualizar(producto);

            return Response.ok(Map.of(
                    "mensaje", "Producto actualizado correctamente.",
                    "idProducto", id
            )).build();

        } catch (RuntimeException ex) {

            LOGGER.log(Level.SEVERE,
                    "Error al actualizar producto mediante REST", ex);

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of(
                            "error", "No fue posible actualizar el producto."
                    ))
                    .build();
        }
    }

}
