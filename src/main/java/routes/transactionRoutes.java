package routes;


import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;

import java.util.ArrayList;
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
        /* get("/dashboard", (req, res) -> {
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

         */

        get("/dashboard", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            int userId = user.getId();

            List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId);


            Map<String, Object> model = new HashMap<>();
            model.put("user", user.getUsername());
            model.put("income", transactionManager.getTotalIncome(userId));
            model.put("expense", transactionManager.getTotalExpense(userId));
            model.put("balance", transactionManager.getBalance(userId));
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

            List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId);

            String category = req.queryParams("category");
            String year = req.queryParams("year");
            String month = req.queryParams("month");

            List<Transaction> filtered = new ArrayList<>();

            for (Transaction t : transactions) {
                boolean matchesCategory = category.equals("none") || t.getCategory().equals(category);
                boolean matchesYear = year.equals("none") || String.valueOf(t.getDate().getYear()).equals(year);
                boolean matchesMonth = true;

                if (!month.equals("none")) {
                    String[] parts = t.getDate().toString().split("-"); //YYYY-MM-DD
                    if (parts.length >= 2) {
                        String monthPart = parts[1]; // MM
                        String formattedMonth = String.format("%02d", Integer.parseInt(month));
                        matchesMonth = monthPart.equals(formattedMonth);
                    } else {
                        matchesMonth = false;
                    }
                }

                if (matchesCategory && matchesYear && matchesMonth) {
                    filtered.add(t);
                }
            }

            Map<String, Object> model = new HashMap<>();
            model.put("transactions", filtered);
            model.put("selectedCategory", category);
            if (year != null) model.put("selectedYear", year);
            if (month != null) model.put("selectedMonth", month);

            return new ModelAndView(model, "dashboard");
        }, new JadeTemplateEngine());


    }
}
