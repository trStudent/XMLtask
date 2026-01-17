package utils;

import org.w3c.dom.*; // Для работы с DOM-структурой XML
import javax.xml.XMLConstants;
import javax.xml.parsers.*; // Для создания парсера документов
import javax.xml.transform.*; // Для сохранения XML в файл
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.*; // Для проверки XML по XSD-схеме
import javax.xml.xpath.*; // Для навигации и поиска в XML
import javax.swing.*; // Для создания GUI
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

/**
 * Основной класс приложения для управления библиотекой.
 * Наследуется от JFrame для создания графического окна.
 */
public class XMLBookManager extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Пути к файлам данных и схемы
    private static final String XML_PATH = "library.xml";
    private static final String XSD_PATH = "library.xsd";
    
    private Document doc; // Объектное представление всего XML-документа в памяти (DOM)
    private JTable table; // Таблица для отображения данных пользователю
    private DefaultTableModel tableModel; // Модель данных для управления строками таблицы

    public XMLBookManager() {
        setTitle("Библиотечная система (DOM/XPath/XSD)");
        setSize(900, 600);
        // Закрываем только это окно при нажатии на крестик
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        // Центрируем окно на экране
        setLocationRelativeTo(null);
        
        try {
            // 1. Сначала проверяем XML на ошибки и загружаем его
            validateAndLoadXML();
            // 2. Создаем интерфейс
            initUI();
            // 3. Заполняем таблицу данными из загруженного документа
            refreshTable(doc.getElementsByTagName("book"));
        } catch (Exception e) {
            // Если на этапе загрузки или валидации произошла ошибка, выводим сообщение
            JOptionPane.showMessageDialog(this, "Ошибка при загрузке: " + e.getMessage());
        }
    }

    /**
     * Валидация документа по XSD-схеме и загрузка в DOM-дерево.
     */
    private void validateAndLoadXML() throws Exception {
        // Создаем фабрику для работы со схемами
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        // Загружаем файл схемы
        Schema schema = factory.newSchema(new File(XSD_PATH));
        // Создаем валидатор
        Validator validator = schema.newValidator();
        // Проверяем XML-файл. Если он не соответствует XSD, вылетит исключение
        validator.validate(new javax.xml.transform.stream.StreamSource(new File(XML_PATH)));

        // Если валидация прошла успешно, парсим файл в Document (DOM)
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        doc = dBuilder.parse(new File(XML_PATH));
        // Нормализация структуры (удаление пустых текстовых узлов)
        doc.getDocumentElement().normalize();
    }

    /**
     * Инициализация компонентов интерфейса (таблица, кнопки).
     */
    private void initUI() {
        // Заголовки колонок таблицы
        String[] columns = {"ID", "Название", "Автор", "Год", "Цена", "Категория", "Всего", "В наличии"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        // Помещаем таблицу в панель прокрутки
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Панель управления с кнопками внизу окна
        JPanel panel = new JPanel(new GridLayout(2, 4, 5, 5));
        JButton btnAdd = new JButton("Добавить книгу");
        JButton btnSearch = new JButton("Поиск");
        JButton btnPrice = new JButton("Изменить цену");
        JButton btnIssue = new JButton("Выдать книгу");
        JButton btnReset = new JButton("Сброс фильтра");
        JButton btnSave = new JButton("Сохранить XML");

        // Добавляем кнопки на панель
        panel.add(btnAdd); panel.add(btnSearch); panel.add(btnPrice);
        panel.add(btnIssue); panel.add(btnReset); panel.add(btnSave);
        add(panel, BorderLayout.SOUTH);

        // Назначаем действия кнопкам (используем лямбда-выражения)
        btnAdd.addActionListener(e -> addBook());
        btnSearch.addActionListener(e -> searchBooks());
        btnPrice.addActionListener(e -> updatePrice());
        btnIssue.addActionListener(e -> borrowBook());
        btnReset.addActionListener(e -> refreshTable(doc.getElementsByTagName("book")));
        btnSave.addActionListener(e -> saveXML());
    }

    /**
     * Перерисовывает таблицу на основе списка узлов (NodeList).
     */
    private void refreshTable(NodeList list) {
        tableModel.setRowCount(0); // Очищаем таблицу
        for (int i = 0; i < list.getLength(); i++) {
            Node node = list.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element b = (Element) node;
                // Извлекаем данные из атрибутов и вложенных тегов
                tableModel.addRow(new Object[]{
                    b.getAttribute("id"),
                    b.getElementsByTagName("title").item(0).getTextContent(),
                    b.getElementsByTagName("author").item(0).getTextContent(),
                    b.getElementsByTagName("year").item(0).getTextContent(),
                    b.getElementsByTagName("price").item(0).getTextContent(),
                    b.getElementsByTagName("category").item(0).getTextContent(),
                    b.getAttribute("total_count"),
                    b.getAttribute("available_count")
                });
            }
        }
    }

    /**
     * Создает диалоговое окно для ввода новой книги и добавляет её в DOM.
     */
    private void addBook() {
        // Создаем поля ввода
        JTextField idField = new JTextField(5);
        JTextField titleField = new JTextField(15);
        JTextField authorField = new JTextField(15);
        JTextField yearField = new JTextField(5);
        JTextField priceField = new JTextField(7);
        JTextField catField = new JTextField(10);

        // Формируем панель формы
        JPanel myPanel = new JPanel(new GridLayout(6, 2, 10, 5));
        myPanel.add(new JLabel("ID:")); myPanel.add(idField);
        myPanel.add(new JLabel("Название:")); myPanel.add(titleField);
        myPanel.add(new JLabel("Автор:")); myPanel.add(authorField);
        myPanel.add(new JLabel("Год издания:")); myPanel.add(yearField);
        myPanel.add(new JLabel("Цена:")); myPanel.add(priceField);
        myPanel.add(new JLabel("Категория:")); myPanel.add(catField);

        // Показываем окно. Если нажата "OK", создаем элементы XML
        int result = JOptionPane.showConfirmDialog(null, myPanel, 
                   "Введите данные новой книги", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                if (idField.getText().isEmpty() || titleField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "ID и Название обязательны!");
                    return;
                }

                // Создаем новый узел <book>
                Element newBook = doc.createElement("book");
                newBook.setAttribute("id", idField.getText());
                newBook.setAttribute("total_count", "1");
                newBook.setAttribute("available_count", "1");

                // Добавляем дочерние текстовые элементы
                addChild(newBook, "title", titleField.getText());
                addChild(newBook, "author", authorField.getText());
                addChild(newBook, "year", yearField.getText());
                addChild(newBook, "price", priceField.getText());
                addChild(newBook, "category", catField.getText());

                // Добавляем книгу в корень документа
                doc.getDocumentElement().appendChild(newBook);
                refreshTable(doc.getElementsByTagName("book"));
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка при добавлении данных");
            }
        } 
    }

    /**
     * Вспомогательный метод для создания вложенного текстового узла.
     */
    private void addChild(Element parent, String name, String text) {
        Element node = doc.createElement(name);
        node.appendChild(doc.createTextNode(text));
        parent.appendChild(node);
    }

    /**
     * Выполняет поиск книг с использованием технологии XPath.
     */
    private void searchBooks() {
        String[] options = {"author", "year", "category"};
        int choice = JOptionPane.showOptionDialog(null, "По какому полю искать?", "Поиск", 
                0, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        
        String value = JOptionPane.showInputDialog("Введите значение для поиска:");
        if (value == null || value.isEmpty()) return;

        try {
            // Создаем объект XPath
            XPath xPath = XPathFactory.newInstance().newXPath();
            // Формируем выражение, например: //book[author='James Gosling']
            String expression = String.format("//book[%s='%s']", options[choice], value);
            // Выполняем поиск и получаем список найденных узлов
            NodeList list = (NodeList) xPath.compile(expression).evaluate(doc, XPathConstants.NODESET);
            // Обновляем таблицу результатами поиска
            refreshTable(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Изменение текстового содержимого узла <price> в DOM-дереве.
     */
    private void updatePrice() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите книгу в таблице!");
            return;
        }
        String id = table.getValueAt(row, 0).toString();
        String newPrice = JOptionPane.showInputDialog("Новая цена:");
        if (newPrice == null) return;

        NodeList books = doc.getElementsByTagName("book");
        for (int i = 0; i < books.getLength(); i++) {
            Element b = (Element) books.item(i);
            // Ищем нужную книгу по атрибуту ID
            if (b.getAttribute("id").equals(id)) {
                b.getElementsByTagName("price").item(0).setTextContent(newPrice);
                break;
            }
        }
        refreshTable(doc.getElementsByTagName("book"));
    }

    /**
     * Модификация значения атрибута available_count.
     */
    private void borrowBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите книгу в таблице!");
            return;
        }
        String id = table.getValueAt(row, 0).toString();

        NodeList books = doc.getElementsByTagName("book");
        for (int i = 0; i < books.getLength(); i++) {
            Element b = (Element) books.item(i);
            if (b.getAttribute("id").equals(id)) {
                int count = Integer.parseInt(b.getAttribute("available_count"));
                if (count > 0) {
                    // Уменьшаем количество доступных книг
                    b.setAttribute("available_count", String.valueOf(count - 1));
                    JOptionPane.showMessageDialog(this, "Книга выдана!");
                } else {
                    JOptionPane.showMessageDialog(this, "Нет в наличии!");
                }
                break;
            }
        }
        refreshTable(doc.getElementsByTagName("book"));
    }

    /**
     * Сохранение текущего состояния DOM-документа из памяти обратно в файл library.xml.
     */
    private void saveXML() {
        try {
            // Используем Transformer для записи XML
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            // Настройка отступов для красивого формата
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(XML_PATH));
            transformer.transform(source, result);
            
            JOptionPane.showMessageDialog(this, "Файл успешно сохранен!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + e.getMessage());
        }
    }
}