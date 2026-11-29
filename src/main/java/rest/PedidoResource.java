package rest;

import com.dwi.prytecnoservicio.dao.PedidoDAO;
import com.dwi.prytecnoservicio.factory.DAOFactory;
import java.util.logging.Logger;

/**
 *
 * @author Miguel Angel
 */
public class PedidoResource {
     private static final Logger LOGGER
            = Logger.getLogger(ProductoResource.class.getName());

    private final PedidoDAO productoDAO = DAOFactory.crearPedidoDAO();
    
    
    
}
