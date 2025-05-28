import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;

import java.util.Map;
import java.util.HashMap;

import static spark.Spark.*;

public class Main {
    public static void main(String[] args) {
        staticFiles.location("/templates"); // Looks for files in src/main/resources/public
        JadeTemplateEngine engine = new JadeTemplateEngine();

        get("/hi", (req, res) -> "Hello!");

// Route: Show form
        get("/", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            return new ModelAndView(model, "budget_form");
        }, new JadeTemplateEngine());

        post("/budget", (req, res) -> {
            String groceryInput = req.queryParams("groceries");
            Map<String, Object> model = new HashMap<>();

            try {
                float groceries = Float.parseFloat(groceryInput);

                if (Float.isInfinite(groceries)) {
                    model.put("error", "Number too large.");
                } else {
                    model.put("groceries", groceries);
                }

            // maybe redundant because letters can't be inputs
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: " + groceryInput);
                model.put("error", "Invalid number format.");
            }

            return new ModelAndView(model, "budget_result");
        }, new JadeTemplateEngine());

        /* staticFiles.location("src/main/resources/webdesign");
        //this u change to your folder“ // Looks for files in src/main/resources/public

                // Route: Show login page
                get("/", (req, res) -> {
                    res.redirect("index.html");
                    return null;
                });


        get("/",
                (req, res) -> {
                    return "hello world";
                }
        );

        // pattern
        get("/", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            model.put("example", "value");
            return new ModelAndView(model, "template_name"); // no .jade
        }, new JadeTemplateEngine());
        */

        get("/clock",
                (req, res) -> {
                long t = System.currentTimeMillis();
                Map<String, Object> model = new HashMap<>();
                model.put("time", t);
                ModelAndView modelAndView = new ModelAndView(model, "clock");
                return modelAndView;
        }, new JadeTemplateEngine()
        );


        //login-signup
        HashMap<String, User> users = new HashMap<>();

        get("/signup", (req, res) -> {
            System.out.println("GET /signup called");
            Map<String, Object> model = new HashMap<>();
            model.put("error", null);  // no error initially
            return new ModelAndView(model, "sign_up");
        }, new JadeTemplateEngine());

        post("/signup", (req, res) -> {
            String username = req.queryParams("username");
            String password = req.queryParams("password");

            System.out.println("POST /signup called with username: " + username + ", password: " + password);

            if (users.containsKey(username)) {
                Map<String, Object> model = new HashMap<>();
                model.put("error", "Username already exists. Try another.");
                return new ModelAndView(model, "sign_up");
            } else {
                users.put(username, new User(username, password));
                res.redirect("/login");
                return null;
            }
        }, new JadeTemplateEngine());

        get("/login",(req,res) -> {
            Map<String, Object> model = new HashMap<>();
            model.put("error", null);
            return new ModelAndView(model, "login");
        }, new JadeTemplateEngine());

        post("/login", (req, res) -> {
            String username = req.queryParams("username");
            String password = req.queryParams("password");

            User user = users.get(username);

            if (user != null && user.getPassword().equals(password)) {
                req.session(true).attribute("user", user.getUsername());
                res.redirect("/dashboard");
                return null;
            } else {
                Map<String, Object> model = new HashMap<>();
                model.put("error", "Invalid login. Please try again.");
                return new ModelAndView(model, "login");
            }
        }, new JadeTemplateEngine());

    }
}
