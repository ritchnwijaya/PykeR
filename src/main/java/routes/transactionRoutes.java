package routes;


import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;

import java.util.HashMap;
import java.util.List;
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

            TransactionManager manager = new TransactionManager();
            List<Transaction> transactions = manager.getAllTransactions(userId);

            Map<String, Object> model = new HashMap<>();
            model.put("user", user.getUsername());
            model.put("income", manager.getTotalIncome());
            model.put("expense", manager.getTotalExpense());
            model.put("balance", manager.getBalance());
            model.put("transactions", transactions);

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

        post("/transaction/edit", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            int id = Integer.parseInt(req.queryParams("id"));
            String name = req.queryParams("name");
            double amount = Double.parseDouble(req.queryParams("amount"));
            String type = req.queryParams("type");
            String category = req.queryParams("category");
            LocalDate date = LocalDate.parse(req.queryParams("date"));

            Transaction updated = new Transaction(name, amount, type, category, date);
            updated.setId(id);

            TransactionDAO.updateTransaction(updated, user.getId());
            res.redirect("/dashboard");
            return null;
        });

        get("/transaction/filter", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }
            int userId = user.getId();
            String category = req.queryParams("category");
            String year = req.queryParams("year");
            String month = req.queryParams("month");

            TransactionManager manager = new TransactionManager();
            manager.getAllTransactions(userId);
            List<Transaction> filtered = manager.getFilteredTransactions(category, year, month);


            Map<String, Object> model = new HashMap<>();
            model.put("user", user.getUsername());
            model.put("transactions", filtered);
            model.put("selectedCategory", category);
            if (year != null) model.put("selectedYear", year);
            if (month != null) model.put("selectedMonth", month);

            return new ModelAndView(model, "dashboard");
        }, new JadeTemplateEngine());


    }

}
