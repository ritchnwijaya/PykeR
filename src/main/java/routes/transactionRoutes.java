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

            // Pagination logic
            int pageSize = 10;
            int page = 1;
            String pageParam = req.queryParams("page");
            if (pageParam != null) {
                try {
                    page = Integer.parseInt(pageParam);
                    if (page < 1) page = 1;
                } catch (NumberFormatException ignored) {}
            }
            int offset = (page - 1) * pageSize;

            // Fetch paginated transactions
            var transactions = TransactionDAO.getTransactionsByPage(userId, pageSize, offset);
            int totalCount = TransactionDAO.countTransactionsByUser(userId);
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);

            Map<String, Object> model = new HashMap<>();
            model.put("user", user.getUsername());
            model.put("income", transactionManager.getTotalIncome(userId));
            model.put("expense", transactionManager.getTotalExpense(userId));
            model.put("balance", transactionManager.getBalance(userId));
            model.put("transactions", transactions);
            model.put("page", page);
            model.put("totalPages", totalPages);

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

    }
}
