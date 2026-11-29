package rest;

import com.dwi.prytecnoservicio.dao.ProductoDAO;
import com.dwi.prytecnoservicio.impl.ProductoDAOImpl;
import com.dwi.prytecnoservicio.model.Producto;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)

public class ProductoResource {
    private static final Logger LOGGER =
            Logger.getLogger(ProductoResource.class.getName());
    
    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    
    @GET
    public Response listar() {
         try {
            List<Producto> productos = productoDAO.listar();
            return Response.ok(productos).build();
 
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,
                "Error al consultar servicios mediante REST", ex);
            return Response.status(
                Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of(
                    "error",
                    "No fue posible consultar los servicios."))
                .build();
        }
    }

}
