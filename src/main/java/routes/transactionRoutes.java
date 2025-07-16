package routes;

import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;
import spark.Request;
import spark.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

import model.User;
import model.TransactionManager;
import dao.TransactionDAO;
import model.Transaction;

import static spark.Spark.*;

public class transactionRoutes {

    private static TransactionManager transactionManager;

    private static final String DASHBOARD = "/dashboard";
    private static final String ADD_TRANSACTION = "/transaction/add";
    private static final String DELETE_TRANSACTION = "/transaction/delete";
    private static final String EDIT_TRANSACTION = "/transaction/edit";
    private static final String FILTER_TRANSACTION = "/transaction/filter";

    public static void setUp(TransactionManager tm) {
        transactionManager = tm;

        get(DASHBOARD, (req, res) -> {
            User user = getAuthenticatedUser(req, res);
            if (user == null) return null;

            int userId = user.getId();
            List<Transaction> transactions = transactionManager.getAllTransactions(userId);

            Map<String, Object> model = new HashMap<>();
            model.put("user", user.getUsername());
            model.put("income", transactionManager.getTotalIncome());
            model.put("expense", transactionManager.getTotalExpense());
            model.put("balance", transactionManager.getBalance());
            model.put("transactions", transactions);

            return new ModelAndView(model, "dashboard");
        }, new JadeTemplateEngine());

        post(ADD_TRANSACTION, (req, res) -> {
            User user = getAuthenticatedUser(req, res);
            if (user == null) return null;

            String name = req.queryParams("name");
            double amount = safeParseDouble(req.queryParams("amount"));
            String type = req.queryParams("type");
            String category = req.queryParams("category");
            LocalDate date = safeParseDate(req.queryParams("date"));

            Transaction t = new Transaction(name, amount, type, category, date);
            TransactionDAO.insertTransaction(t, user.getId());

            res.redirect(DASHBOARD);
            return null;
        });

        post(DELETE_TRANSACTION, (req, res) -> {
            User user = getAuthenticatedUser(req, res);
            if (user == null) return null;

            int transactionId = safeParseInt(req.queryParams("transactionId"));
            int userId = user.getId();

            TransactionDAO.deleteTransactionByUser(transactionId, userId);

            res.redirect(DASHBOARD);
            return null;
        });

        post(EDIT_TRANSACTION, (req, res) -> {
            User user = getAuthenticatedUser(req, res);
            if (user == null) return null;

            int id = safeParseInt(req.queryParams("id"));
            String name = req.queryParams("name");
            double amount = safeParseDouble(req.queryParams("amount"));
            String type = req.queryParams("type");
            String category = req.queryParams("category");
            LocalDate date = safeParseDate(req.queryParams("date"));

            Transaction updated = new Transaction(name, amount, type, category, date);
            updated.setId(id);

            TransactionDAO.updateTransaction(updated, user.getId());

            res.redirect(DASHBOARD);
            return null;
        });

        get(FILTER_TRANSACTION, (req, res) -> {
            User user = getAuthenticatedUser(req, res);
            if (user == null) return null;

            int userId = user.getId();
            String category = req.queryParams("category");
            String year = req.queryParams("year");
            String month = req.queryParams("month");

            transactionManager.getAllTransactions(userId);
            List<Transaction> filtered = transactionManager.getFilteredTransactions(category, year, month);

            Map<String, Object> model = new HashMap<>();
            model.put("user", user.getUsername());
            model.put("transactions", filtered);
            model.put("selectedCategory", category);
            if (year != null) model.put("selectedYear", year);
            if (month != null) model.put("selectedMonth", month);

            return new ModelAndView(model, "dashboard");
        }, new JadeTemplateEngine());
    }

    // Helper method for user auth check and redirect
    private static User getAuthenticatedUser(Request req, Response res) {
        User user = req.session().attribute("user");
        if (user == null) {
            res.redirect("/login");
            return null;
        }
        return user;
    }

    // Safe parse int with fallback to -1 if invalid
    private static int safeParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return -1; // or handle better depending on requirements
        }
    }

    // Safe parse double with fallback to 0.0 if invalid
    private static double safeParseDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0;
        }
    }

    // Safe parse LocalDate, returns null if invalid
    private static LocalDate safeParseDate(String s) {
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            return null;
        }
    }
}
