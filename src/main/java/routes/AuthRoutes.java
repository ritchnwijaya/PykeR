package routes;

import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;

import java.util.HashMap;
import java.util.Map;

import dao.UserDAO;
import model.User;

import static spark.Spark.*;

public class AuthRoutes {

    // Route and Template Constants
    private static final String SIGNUP_ROUTE = "/signup";
    private static final String LOGIN_ROUTE = "/login";
    private static final String LOGOUT_ROUTE = "/logout";
    private static final String DASHBOARD_ROUTE = "/dashboardmain";

    private static final String SIGNUP_TEMPLATE = "sign_up";
    private static final String LOGIN_TEMPLATE = "login";

    public static void setUp() {

        get(SIGNUP_ROUTE, (req, res) -> {
            return new ModelAndView(createErrorModel(null), SIGNUP_TEMPLATE);
        }, new JadeTemplateEngine());

        post(SIGNUP_ROUTE, (req, res) -> {
            String username = req.queryParams("username");
            String password = req.queryParams("password");

            if (username == null || username.trim().isEmpty() ||
                    password == null || password.trim().isEmpty()) {
                return new ModelAndView(createErrorModel("Username and password cannot be empty"), SIGNUP_TEMPLATE);
            }

            if (UserDAO.userExists(username)) {
                return new ModelAndView(createErrorModel("Username already exists"), SIGNUP_TEMPLATE);
            }

            UserDAO.insertUser(new User(username, password));
            res.redirect(LOGIN_ROUTE);
            return null;
        }, new JadeTemplateEngine());

        get(LOGIN_ROUTE, (req, res) -> {
            return new ModelAndView(createErrorModel(null), LOGIN_TEMPLATE);
        }, new JadeTemplateEngine());

        post(LOGIN_ROUTE, (req, res) -> {
            String username = req.queryParams("username");
            String password = req.queryParams("password");

            User user = UserDAO.getUser(username);

            if (user != null && user.getPassword().equals(password)) {
                req.session(true).attribute("user", user);
                res.redirect(DASHBOARD_ROUTE);
                return null;
            } else {
                return new ModelAndView(createErrorModel("Invalid login. Try again."), LOGIN_TEMPLATE);
            }
        }, new JadeTemplateEngine());

        get(LOGOUT_ROUTE, (req, res) -> {
            req.session().invalidate();
            res.redirect(LOGIN_ROUTE);
            return null;
        });
    }

    private static Map<String, Object> createErrorModel(String errorMessage) {
        Map<String, Object> model = new HashMap<>();
        model.put("error", errorMessage);
        return model;
    }
}
