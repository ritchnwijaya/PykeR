package routes;

import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.User;
import dao.TransactionDAO;
import model.Transaction;
import model.TransactionManager;
import static spark.Spark.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Locale;

public class ChartRoutes {

    public static void setUp(TransactionManager transactionManager){

        get("/dashboardmain", (req, res) -> {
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
            model.put("selectedYear", "-");
            model.put("selectedMonth", "-");

            return new ModelAndView(model, "dashboardmain");
        }, new JadeTemplateEngine());


        get("/dashboardmain/filter", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }
            int userId = user.getId();
            String year = req.queryParams("year");
            String month = req.queryParams("month");


            List<Transaction> filtered = TransactionManager.getFilteredTransactions(userId, year, month);

            double filteredIncome = 0;
            double filteredExpense = 0;

            for (Transaction t : filtered) {
                if (t.getType().equals("income")) {
                    filteredIncome += t.getAmount();
                } else if (t.getType().equals("expense")) {
                    filteredExpense += t.getAmount();
                }
            }

            double filteredBalance = filteredIncome - filteredExpense;

            Map<String, Object> model = new HashMap<>();
            model.put("transactions", filtered);
            model.put("user", user.getUsername());
            model.put("income", filteredIncome);
            model.put("expense", filteredExpense);
            model.put("balance", filteredBalance);
            if (year != null) model.put("selectedYear", year);
            if (month != null && !month.equals("none")) {
                model.put("selectedMonth", month);
            } else {
                model.put("selectedMonth", "-");
            }

            return new ModelAndView(model, "dashboardmain");
        }, new JadeTemplateEngine());








        get("/charts", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            Map<String, Object> model = new HashMap<>();
            List<Transaction> transactions = TransactionDAO.getTransactionsByUser(user.getId());

            // Group transactions by month and type
            Map<String, Double> monthlyIncome = new LinkedHashMap<>();
            Map<String, Double> monthlyExpense = new LinkedHashMap<>();

            for (Transaction t : transactions) {
                String monthLabel = t.getDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + t.getDate().getYear();
                if (t.getType().equalsIgnoreCase("income")) {
                    monthlyIncome.merge(monthLabel, t.getAmount(), Double::sum);
                } else if (t.getType().equalsIgnoreCase("expense")) {
                    monthlyExpense.merge(monthLabel, t.getAmount(), Double::sum);
                }
            }

            // Group transactions by category and type
            Map<String, Double> incomeByCategory = new HashMap<>();
            Map<String, Double> expenseByCategory = new HashMap<>();

            for (Transaction t : transactions) {
                if (t.getType().equalsIgnoreCase("income")) {
                    incomeByCategory.merge(t.getCategory(), t.getAmount(), Double::sum);
                } else if (t.getType().equalsIgnoreCase("expense")) {
                    expenseByCategory.merge(t.getCategory(), t.getAmount(), Double::sum);
                }
            }

            Set<String> allMonths = mergeKeys(monthlyIncome, monthlyExpense);

            // Put JSON strings into the model
            model.put("labels", toJsonArray(allMonths));
            model.put("income", toJsonArrayValues(monthlyIncome, allMonths));
            model.put("expense", toJsonArrayValues(monthlyExpense, allMonths));

            model.put("incomeCategoryLabels", toJsonArray(incomeByCategory.keySet()));
            model.put("incomeCategoryValues", toJsonArrayValues(incomeByCategory));

            model.put("expenseCategoryLabels", toJsonArray(expenseByCategory.keySet()));
            model.put("expenseCategoryValues", toJsonArrayValues(expenseByCategory));

            // Debug prints - check server console logs to verify data
            System.out.println("labels: " + model.get("labels"));
            System.out.println("income: " + model.get("income"));
            System.out.println("expense: " + model.get("expense"));

            return new ModelAndView(model, "chart_page");
        }, new JadeTemplateEngine());

    }

    //  Helper Methods

    private static String toJsonArray(Collection<String> items) {
        return items.stream()
                .map(s -> "\"" + s.replace("\"", "\\\"") + "\"")  // escape quotes just in case
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String toJsonArrayValues(Map<String, Double> map, Collection<String> keys) {
        return keys.stream()
                .map(k -> String.format("%.2f", map.getOrDefault(k, 0.0)))
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String toJsonArrayValues(Map<String, Double> map) {
        return map.values().stream()
                .map(v -> String.format("%.2f", v))
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static Set<String> mergeKeys(Map<String, Double> m1, Map<String, Double> m2) {
        Set<String> keys = new LinkedHashSet<>();
        keys.addAll(m1.keySet());
        keys.addAll(m2.keySet());
        return keys;
    }



}
