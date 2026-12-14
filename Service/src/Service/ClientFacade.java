package Service;

import DAO.CourseFunctions;
import DAO.StudentFunctions;
import model.Credentials;

/**
 * Base class for all Facades in the system.
 */
public abstract class ClientFacade {
    protected CourseFunctions courseDao = CourseFunctions.getInstance();
    protected StudentFunctions studentDao = StudentFunctions.getInstance();

    public abstract boolean login(Credentials credentials);
}