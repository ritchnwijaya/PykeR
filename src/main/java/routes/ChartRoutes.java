package routes;

import spark.ModelAndView;
import spark.template.jade.JadeTemplateEngine;

import java.text.DecimalFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.time.format.TextStyle;
import java.time.Month;
import java.util.Locale;

import model.User;
import dao.TransactionDAO;
import model.Transaction;
import model.TransactionManager;

import static spark.Spark.*;

public class ChartRoutes {

    public static void setUp(TransactionManager transactionManager) {

        get("/dashboardmain", (req, res) -> {
            User user = req.session().attribute("user");
            if (user == null) {
                res.redirect("/login");
                return null;
            }

            int userId = user.getId();
            int defaultYear = 2025;
            List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId).stream()
                    .filter(t -> t.getDate().getYear() == defaultYear)
                    .toList();

            Map<String, Object> model = buildChartModel(transactions, user, String.valueOf(defaultYear), "none");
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

            TransactionManager manager = new TransactionManager();
            manager.getAllTransactions(userId);
            List<Transaction> filtered = manager.getFilteredTransactions(year,month);


            Map<String, Object> model = buildChartModel(filtered, user, year, month);
            return new ModelAndView(model, "dashboardmain");
        }, new JadeTemplateEngine());
    }

    // ✅ CHART MODEL BUILDER
    private static Map<String, Object> buildChartModel(List<Transaction> transactions, User user, String year, String month) {
        Map<String, Double> incomeByMonth = new LinkedHashMap<>();
        Map<String, Double> expenseByMonth = new LinkedHashMap<>();
        Map<String, Double> incomeCategories = new HashMap<>();
        Map<String, Double> expenseCategories = new HashMap<>();

        double totalIncome = 0, totalExpense = 0;

        for (Transaction t : transactions) {
            String monthLabel = t.getDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + t.getDate().getYear();
            if ("income".equalsIgnoreCase(t.getType())) {
                totalIncome += t.getAmount();
                incomeByMonth.merge(monthLabel, t.getAmount(), Double::sum);
                incomeCategories.merge(t.getCategory(), t.getAmount(), Double::sum);
            } else if ("expense".equalsIgnoreCase(t.getType())) {
                totalExpense += t.getAmount();
                expenseByMonth.merge(monthLabel, t.getAmount(), Double::sum);
                expenseCategories.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }

        List<String> allLabels = mergeKeys(incomeByMonth, expenseByMonth);

        Map<String, Object> model = new HashMap<>();
        DecimalFormat df = new DecimalFormat("#.00");
        model.put("user", user.getUsername());
        model.put("income", df.format(totalIncome));
        model.put("expense", df.format(totalExpense));
        model.put("balance", df.format(totalIncome - totalExpense));
        if (year != null) model.put("selectedYear", year);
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

    // ✅ HELPERS

    private static String toJsonArray(Collection<String> items) {
        return items.stream()
                .map(s -> "\"" + s.replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String toJsonArrayValues(Map<String, Double> map, Collection<String> keys) {
        return keys.stream()
                .map(k -> map.getOrDefault(k, 0.0))
                .map(String::valueOf)  // ✅ Ensures numbers not strings
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String toJsonArrayValues(Map<String, Double> map) {
        return map.values().stream()
                .map(String::valueOf)  // ✅ Ensures numbers not strings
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
                        return null; // skip invalid
                    }
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }


    /*private static List<String> mergeKeys(Map<String, Double> income, Map<String, Double> expense) {
        Set<String> combined = new TreeSet<>((a, b) -> {
            try {
                String[] partsA = a.split(" ");
                String[] partsB = b.split(" ");
                int yearA = Integer.parseInt(partsA[1]);
                int yearB = Integer.parseInt(partsB[1]);
                int monthA = Month.valueOf(partsA[0].toUpperCase(Locale.ENGLISH)).getValue();
                int monthB = Month.valueOf(partsB[0].toUpperCase(Locale.ENGLISH)).getValue();
                return yearA != yearB ? Integer.compare(yearA, yearB) : Integer.compare(monthA, monthB);
            } catch (Exception e) {
                return a.compareTo(b);
            }
        });

        combined.addAll(income.keySet());
        combined.addAll(expense.keySet());
        return new ArrayList<>(combined);
    }*/
}
