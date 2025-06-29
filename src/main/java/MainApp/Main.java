package MainApp;

import routes.Authroutes;
import routes.transactionRoutes;
import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;
import model.TransactionManager;
import routes.ChartRoutes;

import java.util.HashMap;
import java.util.Map;

import static spark.Spark.*;

public class Main {

    public static void main(String[] args) {
        staticFiles.location("/templates"); // Looks for files in src/main/resources/public
        TransactionManager transactionManager = new TransactionManager();

        Authroutes.setUp();
        transactionRoutes.setUp(transactionManager);
        ChartRoutes.setUp(transactionManager);

    }
}
