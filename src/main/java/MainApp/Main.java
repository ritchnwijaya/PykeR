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


/*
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
                res.redirect("/dashboard");
                return null;
            } else {
                Map<String, Object> model = new HashMap<>();
                model.put("error", "Invalid login. Try again.");
                return new ModelAndView(model, "login");
            }
        }, new JadeTemplateEngine());*/

        /*get("/dashboard", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            int userId = user.getId();

            Map<String, Object> model = new HashMap<>();
            model.put("user", user.getUsername()); // Display username in the dashboard
            model.put("income", transactionManager.getTotalIncome(userId));
            model.put("expense", transactionManager.getTotalExpense(userId));
            model.put("balance", transactionManager.getBalance(userId));
            model.put("transactions", transactionManager.getAllTransactions(userId));

            return new ModelAndView(model, "dashboard");
        }, new JadeTemplateEngine());

        post("/transaction/add", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            String name = req.queryParams("name");
            double amount = Double.parseDouble(req.queryParams("amount"));
            String type = req.queryParams("type");
            String category = req.queryParams("category");
            LocalDate date = LocalDate.parse(req.queryParams("date"));

            Transaction t = new Transaction(name, amount, type, category, date);
            TransactionDAO.insertTransaction(t, user.getId());  // Now passes user ID


            res.redirect("/dashboard");
            return null;
        });*/
    }
}
