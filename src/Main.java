import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// Головний клас
public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new SocialNetworkGUI().setVisible(true));
    }
}

// Архітектура: Успадкування, Композиція, Інкапсуляція

// Абстрактний клас. Батьківський клас для Постів та Коментарів.
abstract class Content {
    // Статичне поле (Вимога: Статичні дані) для генерації унікальних ID
    private static int idCounter = 0;

    private final int id;
    private final LocalDateTime publicationDate;
    private String text;
    private int likes;

    // Конструктор для нових об'єктів
    public Content(String text) {
        this.id = ++idCounter;
        this.text = text;
        this.publicationDate = LocalDateTime.now();
        this.likes = 0;
    }

    // Конструктор для завантаження з файлу
    public Content(int id, String text, LocalDateTime date, int likes) {
        this.id = id;
        this.text = text;
        this.publicationDate = date;
        this.likes = likes;
        // Оновлюється лічильник, щоб нові ID не перекрили старі
        if (id > idCounter) idCounter = id;
    }

    public static void resetIdCounter() { idCounter = 0; }

    // Методи доступу та модифікації
    public void setText(String text) { this.text = text; }
    public void addLike() { this.likes++; }

    public int getId() { return id; }
    public String getText() { return text; }
    public LocalDateTime getPublicationDate() { return publicationDate; }
    public int getLikes() { return likes; }
}

// Клас Коментар (Похідний клас)
class Comment extends Content {
    private final User author; // Зв'язок з автором

    public Comment(String text, User author) {
        super(text); // Виклик конструктора батьківського класу
        this.author = author;
    }

    // Конструктор для завантаження
    public Comment(int id, String text, LocalDateTime date, int likes, User author) {
        super(id, text, date, likes);
        this.author = author;
    }

    public User getAuthor() { return author; }
}

// Клас Пост (Похідний клас)
class Post extends Content {
    private String title;
    private int viewCount;
    private final User author;
    private final List<Comment> comments;

    public Post(String title, String text, User author) {
        super(text);
        this.title = title;
        this.author = author;
        this.viewCount = 0;
        this.comments = new ArrayList<>();
    }

    public Post(int id, String title, String text, LocalDateTime date, int likes, int views, User author) {
        super(id, text, date, likes);
        this.title = title;
        this.viewCount = views;
        this.author = author;
        this.comments = new ArrayList<>();
    }

    public void setTitle(String title) { this.title = title; }
    public void addComment(Comment comment) { this.comments.add(comment); }
    public void addView() { this.viewCount++; }

    public String getTitle() { return title; }
    public int getViewCount() { return viewCount; }
    public User getAuthor() { return author; }
    public List<Comment> getComments() { return comments; }
}

// Клас Користувач
class User {
    private static int idCounter = 0;
    private final int id;
    private final FullName fullName; // Композиція: User не існує без імені
    private String email;

    public User(FullName fullName, String email) {
        this.id = ++idCounter;
        this.fullName = fullName;
        this.email = email;
    }

    public User(int id, FullName fullName, String email) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        if (id > idCounter) idCounter = id;
    }

    public void setEmail(String email) { this.email = email; }
    public static void resetIdCounter() { idCounter = 0; }

    public int getId() { return id; }
    public FullName getFullName() { return fullName; }
    public String getEmail() { return email; }

    @Override
    public String toString() { return fullName.toString(); }
}

// Допоміжний клас для опису імені
class FullName {
    private String firstName;
    private String lastName;

    public FullName(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }

    public String getFormattedName() { return firstName + " " + lastName; }

    @Override
    public String toString() { return getFormattedName(); }
}


// Сервісний клас
class SocialNetworkService {
    private final List<User> users; // Список усіх користувачів
    private final List<Post> posts; // Список усіх постів

    // Формат дати для збереження у CSV
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SocialNetworkService() {
        this.users = new ArrayList<>();
        this.posts = new ArrayList<>();
        initTestData(); // Заповнення початковими даними
    }

    // Створення тестових даних
    private void initTestData() {
        if (users.isEmpty()) {
            addUser("Владислав", "Андронакі", "andronaki@gmail.com");
            addUser("Олексій", "Афанасьєв", "afanasev@test.com");
            addUser("Микола", "Бєлов", "belov@test.com");
            addUser("Назар", "Велеменчук", "velemenchuk@gmail.com");
            addUser("Кирило", "Гайда", "gaida@test.com");

            if (!users.isEmpty()) {
                addPost("Привіт світ", "Це мій перший пост! Працюю над курсовою.", users.get(0));
                posts.get(0).addLike(); posts.get(0).addLike(); posts.get(0).addView();
                addComment(posts.get(0), "Вітаю! Удачі з захистом.", users.get(1));

                addPost("Питання по Java", "Як краще реалізувати збереження у файл? JSON чи CSV?", users.get(2));
                posts.get(1).addView(); posts.get(1).addLike();
                addComment(posts.get(1), "CSV простіше парсити.", users.get(0));

                addPost("Відпочинок", "Нарешті вихідні! Їдемо в гори.", users.get(3));
                posts.get(2).addLike(); posts.get(2).addLike(); posts.get(2).addLike(); posts.get(2).addLike();

                addPost("Дедлайн", "До здачі 2 дні.", users.get(0));
            }
        }
    }

    // Методи Create, Update, Delete
    public void addUser(String fName, String lName, String email) {
        users.add(new User(new FullName(fName, lName), email));
    }

    public void updateUser(User user, String fName, String lName, String email) {
        user.getFullName().setFirstName(fName);
        user.getFullName().setLastName(lName);
        user.setEmail(email);
    }

    public void removeUser(User u) {
        users.remove(u);
        // Каскадне видалення: видаляються пости цього автора
        posts.removeIf(p -> p.getAuthor().equals(u));
    }

    public void addPost(String title, String text, User author) {
        posts.add(new Post(title, text, author));
    }

    public void updatePost(Post post, String title, String text) {
        post.setTitle(title);
        post.setText(text);
    }

    public void removePost(Post p) { posts.remove(p); }

    public void addComment(Post post, String text, User author) {
        post.addComment(new Comment(text, author));
    }

    public List<User> getUsers() { return users; }
    public List<Post> getPosts() { return posts; }

    // Реалізація 6 запитів (з варіанту)

    // Кількість постів
    public int getTotalPostsCount() { return posts.size(); }

    // Кількість коментарів до поста
    public int getCommentsCount(Post post) { return post.getComments().size(); }

    // Найактивніший користувач (сума постів + коментарів)
    public User getMostActiveUser() {
        User active = null;
        int max = -1;
        for (User u : users) {
            int count = 0;

            // Проходимо по всіх постах
            for (Post p : posts) {
                if (p.getAuthor().equals(u)) count++;

                for (Comment c : p.getComments()) {
                    if (c.getAuthor().equals(u)) count++;
                }
            }

            if (count > max) { max = count; active = u; }
        }
        return active;
    }

    // Найпопулярніший пост (Перегляди + лайки + коментарі)
    public Post getMostPopularPost() {
        Post popular = null;
        double maxScore = -1;
        for (Post p : posts) {
            double score = p.getViewCount() + (p.getLikes() * 2.0) + (p.getComments().size() * 3.0);
            if (score > maxScore) { maxScore = score; popular = p; }
        }
        return popular;
    }

    // Топ-3 користувачі за лайками
    public List<User> getTop3UsersByLikes() {
        Map<User, Integer> map = new HashMap<>();
        // Підсумовуємо лайки для кожного автора
        for (Post p : posts) {
            map.put(p.getAuthor(), map.getOrDefault(p.getAuthor(), 0) + p.getLikes());
        }
        // Сортуємо мапу за значенням (кількістю лайків) у зворотньому порядку
        return map.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // Робота з файлом
    public void saveToCSV(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {
            // Збереження користувачів
            writer.println("[USERS]");
            for (User u : users) {
                writer.printf("%d;%s;%s;%s%n", u.getId(), u.getFullName().getFirstName(), u.getFullName().getLastName(), u.getEmail());
            }
            // Збереження постів
            writer.println("[POSTS]");
            for (Post p : posts) {
                writer.printf("%d;%s;%s;%d;%s;%d;%d%n",
                        p.getId(), p.getTitle().replace(";", ","), p.getText().replace("\n", "<br>").replace(";", ","),
                        p.getAuthor().getId(), p.getPublicationDate().format(formatter), p.getLikes(), p.getViewCount()
                );
            }
            // Збереження коментарів
            writer.println("[COMMENTS]");
            for (Post p : posts) {
                for (Comment c : p.getComments()) {
                    writer.printf("%d;%s;%d;%d;%s;%d%n",
                            c.getId(), c.getText().replace("\n", "<br>").replace(";", ","), c.getAuthor().getId(), p.getId(),
                            c.getPublicationDate().format(formatter), c.getLikes()
                    );
                }
            }
        }
    }

    public void loadFromCSV(String filename) throws IOException {
        // Очищення поточних даних
        users.clear(); posts.clear();
        User.resetIdCounter(); Content.resetIdCounter();

        // Тимчасові мапи для відновлення зв'язків за ID
        Map<Integer, User> userMap = new HashMap<>();
        Map<Integer, Post> postMap = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(filename), StandardCharsets.UTF_8))) {
            String line;
            String currentSection = "";
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("[") && line.endsWith("]")) { currentSection = line; continue; }

                String[] parts = line.split(";");

                switch (currentSection) {
                    case "[USERS]": // Відновлення користувачів
                        if (parts.length >= 4) {
                            int id = Integer.parseInt(parts[0]);
                            User u = new User(id, new FullName(parts[1], parts[2]), parts[3]);
                            users.add(u); userMap.put(id, u);
                        } break;
                    case "[POSTS]": // Відновлення постів та зв'язку з автором
                        if (parts.length >= 7) {
                            int id = Integer.parseInt(parts[0]);
                            User author = userMap.get(Integer.parseInt(parts[3])); // Пошук автора за ID
                            if (author != null) {
                                Post p = new Post(id, parts[1], parts[2].replace("<br>", "\n"),
                                        LocalDateTime.parse(parts[4], formatter), Integer.parseInt(parts[5]), Integer.parseInt(parts[6]), author);
                                posts.add(p); postMap.put(id, p);
                            }
                        } break;
                    case "[COMMENTS]": // Відновлення коментарів
                        if (parts.length >= 6) {
                            User author = userMap.get(Integer.parseInt(parts[2]));
                            Post post = postMap.get(Integer.parseInt(parts[3])); // Пошук поста за ID
                            if (author != null && post != null) {
                                post.addComment(new Comment(Integer.parseInt(parts[0]), parts[1].replace("<br>", "\n"),
                                        LocalDateTime.parse(parts[4], formatter), Integer.parseInt(parts[5]), author));
                            }
                        } break;
                }
            }
        } catch (Exception e) { throw new IOException("Помилка читання файлу: " + e.getMessage()); }
    }
}


// Графічний інтерфейс
class SocialNetworkGUI extends JFrame {
    private final SocialNetworkService service;
    private JTable userTable, postTable;
    private DefaultTableModel userModel, postModel;
    private JTextArea analyticsArea;

    // Налаштування шрифтів та кольорів
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private final Color BG_COLOR = new Color(245, 245, 250);
    private final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public SocialNetworkGUI() {
        // Встановлення системного стилю
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
            UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        } catch (Exception ignored) {}

        service = new SocialNetworkService();
        setTitle("Курсова: Соціальна мережа");
        setSize(1150, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Центрування вікна
        getContentPane().setBackground(BG_COLOR);
        initUI();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(MAIN_FONT);

        //Вкладка Користувачі
        JPanel userPanel = createStyledPanel();
        userModel = new DefaultTableModel(new String[]{"ID", "Ім'я", "Email"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; } // Заборона редагування в таблиці
        };
        userTable = createStyledTable(userModel);
        userTable.setAutoCreateRowSorter(true); // Сортування по кліку
        userPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel userButtons = new JPanel(); userButtons.setBackground(BG_COLOR);

        // Кнопки
        JButton addUserBtn = createStyledButton("<html><b>+</b> Додати</html>");
        JButton editUserBtn = createStyledButton("<html><b>✎</b> Редагувати</html>");
        JButton delUserBtn = createStyledButton("<html><font color='red'><b>x</b></font> Видалити</html>");

        addUserBtn.addActionListener(ignored -> showAddUserDialog());
        editUserBtn.addActionListener(ignored -> showEditUserDialog());
        delUserBtn.addActionListener(ignored -> deleteUser());

        userButtons.add(addUserBtn);
        userButtons.add(Box.createHorizontalStrut(10));
        userButtons.add(editUserBtn);
        userButtons.add(Box.createHorizontalStrut(10));
        userButtons.add(delUserBtn);
        userPanel.add(userButtons, BorderLayout.SOUTH);

        //Вкладка Пости
        JPanel postPanel = createStyledPanel();
        String[] columns = {
                "ID", "Назва", "Текст", "Автор", "Дата",
                "<html><font color='red'>♥</font></html>",
                "Перегляди", "Коментарі"
        };
        postModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        postTable = createStyledTable(postModel);
        postTable.setAutoCreateRowSorter(true);

        // Налаштування ширини колонок
        postTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        postTable.getColumnModel().getColumn(0).setMaxWidth(40);
        postTable.getColumnModel().getColumn(4).setMinWidth(110);
        postTable.getColumnModel().getColumn(5).setMaxWidth(70);
        postTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        postTable.getColumnModel().getColumn(2).setPreferredWidth(350);

        postPanel.add(new JScrollPane(postTable), BorderLayout.CENTER);

        JPanel postButtons = new JPanel(); postButtons.setBackground(BG_COLOR);

        JButton addPostBtn = createStyledButton("<html><b>+</b> Новий пост</html>");
        JButton editPostBtn = createStyledButton("<html><b>✎</b> Редагувати</html>");
        JButton detailsBtn = createStyledButton("<html><font color='blue'><b>i</b></font> Деталі / Комент</html>");
        JButton likeBtn = createStyledButton("<html><font color='red'>♥</font> Лайк</html>");
        JButton delPostBtn = createStyledButton("<html><font color='red'><b>x</b></font> Видалити</html>");

        addPostBtn.addActionListener(ignored -> showAddPostDialog());
        editPostBtn.addActionListener(ignored -> showEditPostDialog());
        detailsBtn.addActionListener(ignored -> showPostDetails());
        likeBtn.addActionListener(ignored -> addLikeToSelected());
        delPostBtn.addActionListener(ignored -> deletePost());

        postButtons.add(addPostBtn); postButtons.add(Box.createHorizontalStrut(10));
        postButtons.add(editPostBtn); postButtons.add(Box.createHorizontalStrut(10));
        postButtons.add(detailsBtn); postButtons.add(Box.createHorizontalStrut(10));
        postButtons.add(likeBtn); postButtons.add(Box.createHorizontalStrut(10));
        postButtons.add(delPostBtn);
        postPanel.add(postButtons, BorderLayout.SOUTH);

        // Вкладка Аналітика
        JPanel analyticsPanel = createStyledPanel();
        analyticsArea = new JTextArea();
        analyticsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        analyticsArea.setEditable(false);
        analyticsPanel.add(new JScrollPane(analyticsArea), BorderLayout.CENTER);

        JPanel qPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        qPanel.setBackground(BG_COLOR);
        qPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Кнопки для 6 запитів
        JButton btnQ1 = createStyledButton("1. Список користувачів");
        JButton btnQ2 = createStyledButton("2. К-ть постів");
        JButton btnQ3 = createStyledButton("3. К-ть коментарів до поста");
        JButton btnQ4 = createStyledButton("4. Найактивніший користувач");
        JButton btnQ5 = createStyledButton("5. Найпопулярніший пост ");
        JButton btnQ6 = createStyledButton("6. Топ-3 користувачі за лайками");

        btnQ1.addActionListener(ignored -> {
            String users = service.getUsers().stream()
                    .map(u -> u.getId() + ". " + u.getFullName() + " (" + u.getEmail() + ")")
                    .collect(Collectors.joining("\n"));
            analyticsArea.setText("[СПИСОК КОРИСТУВАЧІВ]\n" + users);
        });

        btnQ2.addActionListener(ignored -> analyticsArea.setText("[СТАТИСТИКА]\nЗагальна кількість постів: " + service.getTotalPostsCount()));

        btnQ3.addActionListener(ignored -> {
            String input = JOptionPane.showInputDialog(this, "Введіть ID поста:");
            if (input != null && !input.isEmpty()) {
                try {
                    int pid = Integer.parseInt(input);
                    Post p = service.getPosts().stream().filter(post -> post.getId() == pid).findFirst().orElse(null);
                    if (p != null) {
                        analyticsArea.setText("[ІНФОРМАЦІЯ ПРО ПОСТ]\nНазва: \"" + p.getTitle() + "\"\nКількість коментарів: " + service.getCommentsCount(p));
                    } else { analyticsArea.setText("Пост з ID=" + pid + " не знайдено."); }
                } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Введіть число!"); }
            }
        });

        btnQ4.addActionListener(ignored -> {
            User u = service.getMostActiveUser();
            analyticsArea.setText("[НАЙАКТИВНІШИЙ КОРИСТУВАЧ]\n" + (u != null ? u.getFullName() : "Немає даних"));
        });

        btnQ5.addActionListener(ignored -> {
            Post p = service.getMostPopularPost();
            analyticsArea.setText("[НАЙПОПУЛЯРНІШИЙ ПОСТ]\n" + (p != null ? "\"" + p.getTitle() + "\"\nАвтор: " + p.getAuthor().getFullName() : "Немає даних"));
        });

        btnQ6.addActionListener(ignored -> {
            List<User> list = service.getTop3UsersByLikes();
            String res = list.stream().map(u -> "User: " + u.getFullName()).collect(Collectors.joining("\n"));
            analyticsArea.setText("[ТОП-3 КОРИСТУВАЧІ ЗА ЛАЙКАМИ]\n" + res);
        });

        qPanel.add(btnQ1); qPanel.add(btnQ2); qPanel.add(btnQ3);
        qPanel.add(btnQ4); qPanel.add(btnQ5); qPanel.add(btnQ6);
        analyticsPanel.add(qPanel, BorderLayout.NORTH);

        tabs.addTab("Користувачі", userPanel);
        tabs.addTab("Пости", postPanel);
        tabs.addTab("Аналітика", analyticsPanel);
        add(tabs);

        // Меню Файл
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Файл"); menu.setFont(MAIN_FONT);
        JMenuItem save = new JMenuItem("Зберегти"); save.setFont(MAIN_FONT);
        JMenuItem load = new JMenuItem("Завантажити"); load.setFont(MAIN_FONT);

        save.addActionListener(ignored -> {
            try { service.saveToCSV("data.csv"); JOptionPane.showMessageDialog(this, "Збережено у data.csv!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Помилка: " + ex); }
        });

        load.addActionListener(ignored -> {
            try { service.loadFromCSV("data.csv"); refreshTables(); JOptionPane.showMessageDialog(this, "Завантажено з data.csv!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Помилка: " + ex); }
        });

        menu.add(save); menu.add(load); bar.add(menu);
        setJMenuBar(bar);

        refreshTables();
    }

    // Допоміжні методи для граф інтерфейсу

    private JPanel createStyledPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_COLOR);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return p;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(MAIN_FONT);
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        return btn;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(MAIN_FONT);
        t.setRowHeight(25);
        t.getTableHeader().setFont(HEADER_FONT);
        t.getTableHeader().setBackground(new Color(230, 230, 230));
        return t;
    }

    private void refreshTables() {
        userModel.setRowCount(0);
        for (User u : service.getUsers()) userModel.addRow(new Object[]{u.getId(), u.getFullName(), u.getEmail()});

        postModel.setRowCount(0);
        for (Post p : service.getPosts()) {
            postModel.addRow(new Object[]{
                    p.getId(), p.getTitle(), p.getText(), p.getAuthor().getFullName(),
                    p.getPublicationDate().format(DATE_FORMATTER),
                    p.getLikes(), p.getViewCount(), p.getComments().size()
            });
        }
    }

    private void showAddUserDialog() {
        JTextField f = new JTextField(); f.setFont(MAIN_FONT);
        JTextField l = new JTextField(); l.setFont(MAIN_FONT);
        JTextField em = new JTextField(); em.setFont(MAIN_FONT);
        Object[] msg = {"Ім'я:", f, "Прізвище:", l, "Email:", em};
        if (JOptionPane.showConfirmDialog(this, msg, "Новий користувач", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String email = em.getText();
            if (f.getText().isEmpty() || l.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ім'я та Прізвище обов'язкові!");
            } else if (!Pattern.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$", email)) { // Валідація Email
                JOptionPane.showMessageDialog(this, "Некоректний Email!");
            } else {
                service.addUser(f.getText(), l.getText(), email);
                refreshTables();
            }
        }
    }

    private void showEditUserDialog() {
        int viewRow = userTable.getSelectedRow();
        if (viewRow < 0) { JOptionPane.showMessageDialog(this, "Оберіть користувача!"); return; }
        int modelRow = userTable.convertRowIndexToModel(viewRow);
        User u = service.getUsers().get(modelRow);

        JTextField f = new JTextField(u.getFullName().getFirstName()); f.setFont(MAIN_FONT);
        JTextField l = new JTextField(u.getFullName().getLastName()); l.setFont(MAIN_FONT);
        JTextField em = new JTextField(u.getEmail()); em.setFont(MAIN_FONT);

        Object[] msg = {"Ім'я:", f, "Прізвище:", l, "Email:", em};
        if (JOptionPane.showConfirmDialog(this, msg, "Редагування користувача", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (f.getText().isEmpty() || l.getText().isEmpty()) return;
            service.updateUser(u, f.getText(), l.getText(), em.getText());
            refreshTables();
        }
    }

    private void deleteUser() {
        int viewRow = userTable.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = userTable.convertRowIndexToModel(viewRow);
            User u = service.getUsers().get(modelRow);
            if (JOptionPane.showConfirmDialog(this, "Видалити " + u.getFullName() + "?", "Видалення", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                service.removeUser(u);
                refreshTables();
            }
        } else { JOptionPane.showMessageDialog(this, "Оберіть користувача!"); }
    }

    private void showAddPostDialog() {
        if (service.getUsers().isEmpty()) { JOptionPane.showMessageDialog(this, "Немає користувачів!"); return; }
        JTextField t = new JTextField(); t.setFont(MAIN_FONT);
        JTextArea txt = new JTextArea(5, 20); txt.setFont(MAIN_FONT);
        JComboBox<User> box = new JComboBox<>(service.getUsers().toArray(new User[0])); box.setFont(MAIN_FONT);
        Object[] msg = {"Заголовок:", t, "Текст:", new JScrollPane(txt), "Автор:", box};
        if (JOptionPane.showConfirmDialog(this, msg, "Новий пост", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (t.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Заголовок не може бути порожнім!"); return; }
            service.addPost(t.getText(), txt.getText(), (User) box.getSelectedItem());
            refreshTables();
        }
    }

    private void showEditPostDialog() {
        int viewRow = postTable.getSelectedRow();
        if (viewRow < 0) { JOptionPane.showMessageDialog(this, "Оберіть пост!"); return; }
        int modelRow = postTable.convertRowIndexToModel(viewRow);
        Post p = service.getPosts().get(modelRow);

        JTextField t = new JTextField(p.getTitle()); t.setFont(MAIN_FONT);
        JTextArea txt = new JTextArea(p.getText(), 5, 20); txt.setFont(MAIN_FONT);

        Object[] msg = {"Заголовок:", t, "Текст:", new JScrollPane(txt)};
        if (JOptionPane.showConfirmDialog(this, msg, "Редагування поста", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (t.getText().isEmpty()) return;
            service.updatePost(p, t.getText(), txt.getText());
            refreshTables();
        }
    }

    private void deletePost() {
        int viewRow = postTable.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = postTable.convertRowIndexToModel(viewRow);
            Post p = service.getPosts().get(modelRow);
            if (JOptionPane.showConfirmDialog(this, "Видалити пост \"" + p.getTitle() + "\"?", "Видалення", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                service.removePost(p);
                refreshTables();
            }
        } else { JOptionPane.showMessageDialog(this, "Оберіть пост!"); }
    }

    private void addLikeToSelected() {
        int viewRow = postTable.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = postTable.convertRowIndexToModel(viewRow);
            service.getPosts().get(modelRow).addLike();
            refreshTables();
        } else { JOptionPane.showMessageDialog(this, "Оберіть пост!"); }
    }

    private void showPostDetails() {
        int viewRow = postTable.getSelectedRow();
        if (viewRow < 0) { JOptionPane.showMessageDialog(this, "Оберіть пост!"); return; }

        int modelRow = postTable.convertRowIndexToModel(viewRow);
        Post p = service.getPosts().get(modelRow);

        p.addView();

        refreshTables();

        String comments = p.getComments().stream().map(c ->
                String.format("[%s] #%d %s: %s", c.getPublicationDate().format(DATE_FORMATTER), c.getId(), c.getAuthor().getFullName(), c.getText())
        ).collect(Collectors.joining("\n"));

        JTextArea area = new JTextArea("Текст: " + p.getText() + "\n\n------------------------------\n💬 Коментарі:\n" + (comments.isEmpty() ? "Поки немає коментарів" : comments));
        area.setFont(MAIN_FONT);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(600, 400)); // Ширина 600, Висота 400

        JTextField newCom = new JTextField(); newCom.setFont(MAIN_FONT);
        JComboBox<User> authBox = new JComboBox<>(service.getUsers().toArray(new User[0])); authBox.setFont(MAIN_FONT);

        Object[] msg = {scrollPane, "Ваш коментар:", newCom, "Автор:", authBox};

        if (JOptionPane.showConfirmDialog(this, msg, "Пост: " + p.getTitle(), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!newCom.getText().isEmpty()) {
                service.addComment(p, newCom.getText(), (User) authBox.getSelectedItem());
                refreshTables();
            }
        }
    }
}

