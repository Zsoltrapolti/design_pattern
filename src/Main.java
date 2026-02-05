import decorator.BasicTask;
import decorator.DeadlineTask;
import decorator.ImportantTask;
import model.StudyTask;
import model.Task;
import model.TaskScheduler;
import specification.AndSpecification;
import specification.LongTaskSpecification;
import specification.Specification;
import strategy.IntensiveStrategy;
import strategy.RelaxedStrategy;
import strategy.StudyAdvisor;
import strategy.StudyStrategy;
import ui.TaskTableRenderer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Main {

    private final List<TaskScheduler> schedulers = new ArrayList<>();
    private final List<Task> tasks = new ArrayList<>();
    private DefaultTableModel tableModel;
    private StudyAdvisor studyAdvisor;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().createUI());
    }

    private void createUI() {
        JFrame frame = new JFrame("SmartStudy Planner - Design Patterns Demo");
        frame.setSize(1100, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        frame.add(createMainPanel());
        frame.setVisible(true);
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(createInputPanel(), BorderLayout.NORTH);
        panel.add(createTablePanel(), BorderLayout.CENTER);
        panel.add(createBottomPanel(), BorderLayout.SOUTH);

        return panel;
    }


    private JPanel createInputPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBorder(BorderFactory.createTitledBorder("Feladat létrehozása"));

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField topicField = new JTextField();
        topicField.setBorder(BorderFactory.createTitledBorder("Téma"));

        JTextField timeField = new JTextField();
        timeField.setBorder(BorderFactory.createTitledBorder("Idő (perc)"));

        JTextField priorityField = new JTextField();
        priorityField.setBorder(BorderFactory.createTitledBorder("Prioritás (1-5)"));

        JTextField notesField = new JTextField();
        notesField.setBorder(BorderFactory.createTitledBorder("Jegyzetek (opcionális)"));

        JCheckBox deadlineBox = new JCheckBox("Határidős");
        JCheckBox importantBox = new JCheckBox("Fontos");

        JComboBox<String> strategyBox = new JComboBox<>(new String[]{"Intenzív", "Laza"});
        strategyBox.setBorder(BorderFactory.createTitledBorder("Tanulási Stratégia"));

        JButton addButton = new JButton("➕ Feladat hozzáadása");
        addButton.setFont(new Font("Arial", Font.BOLD, 14));

        addButton.addActionListener(e -> {
            try {
                addTask(
                        topicField.getText(),
                        Integer.parseInt(timeField.getText()),
                        Integer.parseInt(priorityField.getText()),
                        notesField.getText(),
                        deadlineBox.isSelected(),
                        importantBox.isSelected(),
                        strategyBox.getSelectedItem().toString()
                );

                // Clear fields
                topicField.setText("");
                timeField.setText("");
                priorityField.setText("");
                notesField.setText("");
                deadlineBox.setSelected(false);
                importantBox.setSelected(false);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                        "Az idő és prioritás számok kell legyenek!",
                        "Hibás adatbevitel",
                        JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null,
                        ex.getMessage(),
                        "Validációs hiba",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Ismeretlen hiba: " + ex.getMessage(),
                        "Hiba",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        inputPanel.add(topicField);
        inputPanel.add(timeField);
        inputPanel.add(priorityField);
        inputPanel.add(notesField);
        inputPanel.add(deadlineBox);
        inputPanel.add(importantBox);
        inputPanel.add(strategyBox);
        inputPanel.add(addButton);

        outerPanel.add(inputPanel, BorderLayout.CENTER);
        return outerPanel;
    }


    private JPanel createTablePanel() {
        tableModel = new DefaultTableModel(
                new String[]{
                        "Feladat",
                        "Becsült idő (perc)",
                        "Határidős",
                        "Fontos",
                        "Stratégia",
                        "Hosszú feladat",
                        "Státusz"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        JTable table = new JTable(tableModel);
        table.setDefaultRenderer(Object.class, new TaskTableRenderer());
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Feladatok listája"));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }


    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Műveletek"));

        JButton analyzeButton = new JButton("📊 Részletes elemzés");
        JButton strategyButton = new JButton("💡 Stratégia tanácsok");
        JButton filterButton = new JButton("🔍 Kritikus feladatok");
        JButton clearButton = new JButton("🗑️ Összes törlése");

        analyzeButton.setFont(new Font("Arial", Font.BOLD, 12));
        strategyButton.setFont(new Font("Arial", Font.BOLD, 12));
        filterButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearButton.setFont(new Font("Arial", Font.BOLD, 12));

        analyzeButton.addActionListener(e -> analyzeTasks());
        strategyButton.addActionListener(e -> showStrategyAdvice());
        filterButton.addActionListener(e -> filterCriticalTasks());
        clearButton.addActionListener(e -> clearAllTasks());

        panel.add(analyzeButton);
        panel.add(strategyButton);
        panel.add(filterButton);
        panel.add(clearButton);

        return panel;
    }



    private void addTask(String topic,
                         int time,
                         int priority,
                         String notes,
                         boolean deadline,
                         boolean important,
                         String strategyName) {


        StudyTask.Builder builder = new StudyTask.Builder(topic)
                .duration(time)
                .priority(priority);

        if (notes != null && !notes.trim().isEmpty()) {
            builder.notes(notes);
        }

        StudyTask studyTask = builder.build();



        Task task = new BasicTask(
                studyTask.getTopic(),
                studyTask.getDurationMinutes()
        );

        if (important) {
            task = new ImportantTask(task);
        }
        if (deadline) {
            task = new DeadlineTask(task);
        }

        tasks.add(task);



        StudyStrategy strategy = strategyName.equals("Intenzív")
                ? new IntensiveStrategy()
                : new RelaxedStrategy();

        TaskScheduler scheduler = new TaskScheduler(strategy);
        schedulers.add(scheduler);

        studyAdvisor = new StudyAdvisor(strategy);
        int plannedTime = studyAdvisor.planStudyTime(studyTask.getDurationMinutes());


        Specification<Task> longSpec = new LongTaskSpecification();
        Specification<Task> importantSpec = t -> t.getDescription().contains("FONTOS");
        Specification<Task> deadlineSpec = t -> t.getDescription().contains("HATÁRIDŐS");

        Specification<Task> longAndImportant = new AndSpecification<>(longSpec, importantSpec);
        Specification<Task> criticalTask = new AndSpecification<>(longAndImportant, deadlineSpec);

        boolean isLong = longSpec.isSatisfiedBy(task);
        boolean isCritical = criticalTask.isSatisfiedBy(task);
        boolean isLongAndImportant = longAndImportant.isSatisfiedBy(task);

        if (isCritical) {
            JOptionPane.showMessageDialog(
                    null,
                    "⚠️ KRITIKUS FELADAT HOZZÁADVA! ⚠️\n\n" +
                            "Ez a feladat hosszú, fontos ÉS határidős!\n" +
                            "Erősen javasolt az Intenzív stratégia használata.\n\n" +
                            "Ajánlott tanulási idő: " + plannedTime + " perc\n" +
                            "Ajánlott szünet: " + studyAdvisor.recommendBreak() + " perc",
                    "Kritikus Feladat",
                    JOptionPane.WARNING_MESSAGE
            );
        } else if (isLongAndImportant) {
            JOptionPane.showMessageDialog(
                    null,
                    "⚡ Hosszú és fontos feladat észlelve!\n" +
                            "Ajánlott tanulási idő: " + plannedTime + " perc",
                    "Fontos Feladat",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

        String status;
        if (isCritical) {
            status = "🔴 KRITIKUS";
        } else if (isLongAndImportant) {
            status = "🟡 FIGYELEM";
        } else if (isLong) {
            status = "🟠 HOSSZÚ";
        } else {
            status = "🟢 NORMÁL";
        }

        tableModel.addRow(new Object[]{
                task.getDescription(),
                task.getEstimatedTime() + " perc",
                deadline ? "✓ IGEN" : "✗ NEM",
                important ? "✓ IGEN" : "✗ NEM",
                strategyName,
                isLong ? "✓ IGEN" : "✗ NEM",
                status
        });
    }

    private void analyzeTasks() {
        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Nincs még feladat a listában!",
                    "Nincs adat",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Specification<Task> longSpec = new LongTaskSpecification();
        Specification<Task> importantSpec = t -> t.getDescription().contains("FONTOS");
        Specification<Task> deadlineSpec = t -> t.getDescription().contains("HATÁRIDŐS");

        long longTasks = tasks.stream().filter(longSpec::isSatisfiedBy).count();
        long importantTasks = tasks.stream().filter(importantSpec::isSatisfiedBy).count();
        long deadlineTasks = tasks.stream().filter(deadlineSpec::isSatisfiedBy).count();

        int totalTime = tasks.stream().mapToInt(Task::getEstimatedTime).sum();
        double avgTime = tasks.stream().mapToInt(Task::getEstimatedTime).average().orElse(0);

        long intensiveCount = schedulers.stream()
                .filter(s -> s.getScheduleInfo().contains("Intenzív"))
                .count();
        long relaxedCount = schedulers.size() - intensiveCount;

        String analysis = String.format(
                "📊 FELADAT ELEMZÉS\n\n" +
                        "Összes feladat: %d\n" +
                        "━━━━━━━━━━━━━━━━━━━━\n\n" +
                        "📋 Típusok szerint:\n" +
                        "   • Hosszú feladatok (>60 perc): %d\n" +
                        "   • Fontos feladatok: %d\n" +
                        "   • Határidős feladatok: %d\n\n" +
                        "⏱️ Idő statisztika:\n" +
                        "   • Összes idő: %d perc (%.1f óra)\n" +
                        "   • Átlagos idő: %.1f perc\n\n" +
                        "🎯 Stratégiák:\n" +
                        "   • Intenzív: %d\n" +
                        "   • Laza: %d",
                tasks.size(),
                longTasks,
                importantTasks,
                deadlineTasks,
                totalTime,
                totalTime / 60.0,
                avgTime,
                intensiveCount,
                relaxedCount
        );

        JOptionPane.showMessageDialog(
                null,
                analysis,
                "Részletes Elemzés",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showStrategyAdvice() {
        if (schedulers.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Nincs még feladat a listában!",
                    "Nincs adat",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder advice = new StringBuilder("💡 STRATÉGIAI TANÁCSOK\n\n");

        for (int i = 0; i < schedulers.size(); i++) {
            TaskScheduler scheduler = schedulers.get(i);
            Task task = tasks.get(i);

            advice.append(String.format("📌 Feladat %d: %s\n", i + 1, task.getDescription()));
            advice.append(scheduler.getScheduleInfo());
            advice.append("\n\n");
        }

        JTextArea textArea = new JTextArea(advice.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(
                null,
                scrollPane,
                "Stratégiai Tanácsadó",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void filterCriticalTasks() {
        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Nincs még feladat a listában!",
                    "Nincs adat",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Specification<Task> longSpec = new LongTaskSpecification();
        Specification<Task> importantSpec = t -> t.getDescription().contains("FONTOS");
        Specification<Task> criticalSpec = new AndSpecification<>(longSpec, importantSpec);

        List<Task> criticalTasks = tasks.stream()
                .filter(criticalSpec::isSatisfiedBy)
                .collect(Collectors.toList());

        if (criticalTasks.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Nincs kritikus (hosszú ÉS fontos) feladat!",
                    "Szűrés eredménye",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder result = new StringBuilder("🔍 KRITIKUS FELADATOK\n\n");
        result.append("Hosszú (>60 perc) ÉS fontos feladatok:\n\n");

        for (int i = 0; i < criticalTasks.size(); i++) {
            Task task = criticalTasks.get(i);
            result.append(String.format("%d. %s\n   ⏱️ Becsült idő: %d perc\n\n",
                    i + 1,
                    task.getDescription(),
                    task.getEstimatedTime()));
        }

        JOptionPane.showMessageDialog(
                null,
                result.toString(),
                "Kritikus Feladatok (" + criticalTasks.size() + ")",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void clearAllTasks() {
        if (tasks.isEmpty()) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "Biztosan törölni szeretnéd az összes feladatot?",
                "Megerősítés",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.setRowCount(0);
            schedulers.clear();
            tasks.clear();

            JOptionPane.showMessageDialog(null,
                    "Minden feladat törölve!",
                    "Sikeres törlés",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}