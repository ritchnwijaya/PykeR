package routes;

import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;
import java.util.HashMap;
import java.util.Map;
import dao.UserDAO;
import model.User;
import static spark.Spark.*;

public class Authroutes {
    public static void setUp(){
            //login-signup

            get("/signup", (req, res) -> {
                System.out.println("GET /signup called");
                Map<String, Object> model = new HashMap<>();
                model.put("error", null);  // no error initially
                return new ModelAndView(model, "sign_up");
            }, new JadeTemplateEngine());

            post("/signup", (req, res) -> {
                String username = req.queryParams("username");
                String password = req.queryParams("password");

                if (username == null || username.trim().isEmpty() ||
                        password == null || password.trim().isEmpty()) {
                    Map<String, Object> model = new HashMap<>();
                    model.put("error", "Username and password cannot be empty");
                    return new ModelAndView(model, "sign_up");
                }

                if (UserDAO.userExists(username)) {
                    Map<String, Object> model = new HashMap<>();
                    model.put("error", "Username already exists");
                    return new ModelAndView(model, "sign_up");
                }

                UserDAO.insertUser(new User(username, password));
                res.redirect("/login");
                return null;
            }, new JadeTemplateEngine());

            get("/login",(req,res) -> {
                Map<String, Object> model = new HashMap<>();
                model.put("error", null);
                return new ModelAndView(model, "login");
            }, new JadeTemplateEngine());

            post("/login", (req, res) -> {
                String username = req.queryParams("username");
                String password = req.queryParams("password");

                User user = UserDAO.getUser(username);

                if (user != null && user.getPassword().equals(password)) {
                    req.session(true).attribute("user", user);  // Store whole User object
                    res.redirect("/dashboardmain");
                    return null;
                } else {
                    Map<String, Object> model = new HashMap<>();
                    model.put("error", "Invalid login. Try again.");
                    return new ModelAndView(model, "login");
                }
            }, new JadeTemplateEngine());


            get("/logout", (req, res) -> {
                req.session().invalidate(); // Ends the session
                res.redirect("/login");     // Redirects to login page
                return null;
            });



    }

}

