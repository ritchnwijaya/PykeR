package routes;

import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;

import java.text.DecimalFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

import model.User;
import model.Transaction;
import model.TransactionManager;

import static spark.Spark.*;

public class ChartRoutes {

    private static final String ROUTE_DASHBOARD_MAIN = "/dashboardmain";
    private static final String ROUTE_DASHBOARD_FILTER = "/dashboardmain/filter";
    private static final int DEFAULT_YEAR = 2025;

    public static void setUp(TransactionManager transactionManager) {

        get(ROUTE_DASHBOARD_MAIN, (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            int userId = user.getId();
            TransactionManager manager = new TransactionManager();
            List<Transaction> allTransactions = manager.getAllTransactions(userId);
            List<Transaction> filtered = new ArrayList<>();

            for (Transaction t : allTransactions) {
                if (t.getDate().getYear() == DEFAULT_YEAR) {
                    filtered.add(t);
                }
            }

            manager.setTransactions(filtered);

            Map<String, Object> model = buildChartModel(manager, user, String.valueOf(DEFAULT_YEAR), "none");
            return new ModelAndView(model, "dashboardmain");
        }, new JadeTemplateEngine());

        get(ROUTE_DASHBOARD_FILTER, (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            int userId = user.getId();
            String year = req.queryParams("year");
            String month = req.queryParams("month");


            TransactionManager manager = new TransactionManager();
            manager.getAllTransactions(userId);

            List<Transaction> filtered = manager.getFilteredTransactions(year, month);
            manager.setTransactions(filtered);

            Map<String, Object> model = buildChartModel(manager, user, year, month);
            return new ModelAndView(model, "dashboardmain");
        }, new JadeTemplateEngine());
    }

    // CHART MODEL BUILDER
    private static Map<String, Object> buildChartModel(TransactionManager manager, User user, String year, String month) {
        Map<String, Double> incomeByMonth = new LinkedHashMap<>();
        Map<String, Double> expenseByMonth = new LinkedHashMap<>();
        Map<String, Double> incomeCategories = new HashMap<>();
        Map<String, Double> expenseCategories = new HashMap<>();

        List<Transaction> transactions = manager.getTransactions();

        for (Transaction t : transactions) {
            String monthLabel = t.getDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + t.getDate().getYear();

            if ("income".equalsIgnoreCase(t.getType())) {
                incomeByMonth.merge(monthLabel, t.getAmount(), Double::sum);
                incomeCategories.merge(t.getCategory(), t.getAmount(), Double::sum);
            } else if ("expense".equalsIgnoreCase(t.getType())) {
                expenseByMonth.merge(monthLabel, t.getAmount(), Double::sum);
                expenseCategories.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }

        List<String> allLabels = mergeKeys(incomeByMonth, expenseByMonth);

        Map<String, Object> model = new HashMap<>();
        DecimalFormat df = new DecimalFormat("#.00");

        model.put("user", user.getUsername());
        model.put("income", df.format(manager.getTotalIncome()));
        model.put("expense", df.format(manager.getTotalExpense()));
        model.put("balance", df.format(manager.getBalance()));
        if (year != null && !year.isEmpty()) model.put("selectedYear", year);
        model.put("selectedMonth", (month != null && !month.equals("none")) ? month : "-");

        model.put("incomeChartValues", toJsonArrayValues(incomeByMonth, allLabels));
        model.put("expenseChartValues", toJsonArrayValues(expenseByMonth, allLabels));
        model.put("labels", toJsonArray(allLabels));

        model.put("incomeCategoryLabels", toJsonArray(incomeCategories.keySet()));
        model.put("incomeCategoryValues", toJsonArrayValues(incomeCategories));
        model.put("expenseCategoryLabels", toJsonArray(expenseCategories.keySet()));
        model.put("expenseCategoryValues", toJsonArrayValues(expenseCategories));

        return model;
    }

    // HELPERS

    private static String toJsonArray(Collection<String> items) {
        return items.stream()
                .map(s -> "\"" + s.replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String toJsonArrayValues(Map<String, Double> map, Collection<String> keys) {
        return keys.stream()
                .map(k -> map.getOrDefault(k, 0.0))
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String toJsonArrayValues(Map<String, Double> map) {
        return map.values().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static List<String> mergeKeys(Map<String, Double> income, Map<String, Double> expense) {
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(income.keySet());
        allKeys.addAll(expense.keySet());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

        return allKeys.stream()
                .map(label -> {
                    try {
                        YearMonth ym = YearMonth.parse(label, formatter);
                        return new AbstractMap.SimpleEntry<>(label, ym);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

}
