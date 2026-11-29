package rest;

import com.dwi.prytecnoservicio.dao.ProductoDAO;
import com.dwi.prytecnoservicio.factory.DAOFactory;
import com.dwi.prytecnoservicio.model.Producto;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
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
            @QueryParam("categoria") Integer categoria) {

        try {
            List<Producto> productos = productoDAO.listar();

            List<Producto> filtrados = new ArrayList<>();

            for (Producto producto : productos) {

                boolean coincideNombre
                        = nombre == null || nombre.isBlank()
                        || producto.getNombre().toLowerCase()
                                .contains(nombre.trim().toLowerCase());

                boolean coincideCategoria
                        = categoria == null
                        || producto.getCategoria().getIdCategoria()
                        == categoria;

                if (coincideNombre && coincideCategoria) {
                    filtrados.add(producto);
                }
            }

            return Response.ok(filtrados).build();

        } catch (SQLException ex) {

            LOGGER.log(Level.SEVERE,
                    "Error al consultar productos mediante REST", ex);

            return Response.status(
                    Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of(
                            "error",
                            "No fue posible consultar los productos."))
                    .build();
        }
    }

    @POST
    public Response registrar(Producto producto) {

        if (producto == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "Debe proporcionar los datos del producto."
                    ))
                    .build();
        }

        if (producto.getNombre() == null
                || producto.getNombre().isBlank()) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "El nombre del producto es obligatorio."
                    ))
                    .build();
        }

        if (producto.getPrecio() == null || producto.getPrecio() <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "El precio debe ser mayor que cero."
                    ))
                    .build();
        }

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

}
