package routes;


import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;
import java.util.HashMap;
import java.util.Map;
import model.User;
import model.TransactionManager;
import dao.TransactionDAO;
import model.Transaction;
import java.time.LocalDate;
import static spark.Spark.*;


public class transactionRoutes {
    public static void setUp(TransactionManager transactionManager){
        get("/dashboard", (req, res) -> {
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
        });

        post("/transaction/delete", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            int transactionId = Integer.parseInt(req.queryParams("transactionId"));
            int userId = user.getId();

            TransactionDAO.deleteTransactionByUser(transactionId, userId);

            res.redirect("/dashboard");
            return null;
        });
    }
}
