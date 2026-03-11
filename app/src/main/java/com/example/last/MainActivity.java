package com.example.last;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Класс для хранения данных элемента
    private static class ItemData {
        String name;
        String email;

        ItemData(String name, String email) {
            this.name = name;
            this.email = email;
        }

        @Override
        public String toString() {
            return name + "\n" + email;
        }
    }

    // Список данных
    ArrayList<ItemData> dataList;

    // UI элементы
    GridView gvMain;
    EditText etID, etName, etEmail;
    Button btnAdd, btnRead, btnUpdate, btnDelete, btnClear;

    // Адаптер
    ArrayAdapter<ItemData> adapter;

    // Текущая позиция для обновления/удаления
    int currentPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Настройка отступов для системных баров
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Инициализация всех view
        initViews();

        // Инициализация данных
        initData();

        // Настройка GridView
        initGridView();

        // Настройка обработчиков кнопок
        setupButtonListeners();
    }

    private void initViews() {
        // Находим все view по ID
        gvMain = findViewById(R.id.gvMain);
        etID = findViewById(R.id.etID);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        btnAdd = findViewById(R.id.btnAdd);
        btnRead = findViewById(R.id.btnRead);
        btnUpdate = findViewById(R.id.btnUpd);
        btnDelete = findViewById(R.id.btnDel);
        btnClear = findViewById(R.id.btnClear);
    }

    private void initData() {
        // Создаем тестовые данные с разными именами и email
        dataList = new ArrayList<>();
        dataList.add(new ItemData("Alice", "alice@email.com"));
        dataList.add(new ItemData("Bob", "bob@email.com"));
        dataList.add(new ItemData("Charlie", "charlie@email.com"));
        dataList.add(new ItemData("David", "david@email.com"));
        dataList.add(new ItemData("Eve", "eve@email.com"));
        dataList.add(new ItemData("Frank", "frank@email.com"));
        dataList.add(new ItemData("Grace", "grace@email.com"));
        dataList.add(new ItemData("Henry", "henry@email.com"));
    }

    private void initGridView() {
        // Создаем адаптер
        adapter = new ArrayAdapter<>(this,
                R.layout.item,
                R.id.tvText,
                dataList);

        // Устанавливаем адаптер
        gvMain.setAdapter(adapter);

        // Обработчик клика на элемент GridView
        gvMain.setOnItemClickListener((parent, view, position, id) -> {
            // Заполняем поля данными выбранного элемента
            currentPosition = position;
            ItemData item = dataList.get(position);
            etID.setText(String.valueOf(position));
            etName.setText(item.name);
            etEmail.setText(item.email);
        });
    }

    /**
     * Проверяет, существует ли email в списке (исключая указанную позицию)
     * @param email Email для проверки
     * @param excludePosition Позиция, которую нужно исключить из проверки (-1 если не исключать)
     * @return true если email уже существует
     */
    private boolean isEmailExists(String email, int excludePosition) {
        for (int i = 0; i < dataList.size(); i++) {
            if (i != excludePosition && dataList.get(i).email.equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Проверяет корректность email
     */
    private boolean isValidEmail(String email) {
        return email != null &&
                android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void setupButtonListeners() {
        // Кнопка Add - добавление нового элемента
        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            // Валидация имени
            if (name.isEmpty()) {
                Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
                return;
            }

            // Валидация email
            if (email.isEmpty()) {
                Toast.makeText(this, "Введите email", Toast.LENGTH_SHORT).show();
                return;
            }

            // Проверка формата email
            if (!isValidEmail(email)) {
                Toast.makeText(this, "Введите корректный email", Toast.LENGTH_SHORT).show();
                return;
            }

            // Проверка на уникальность email
            if (isEmailExists(email, -1)) {
                Toast.makeText(this, "Пользователь с таким email уже существует", Toast.LENGTH_LONG).show();
                return;
            }

            // Добавляем новый элемент в список
            dataList.add(new ItemData(name, email));
            adapter.notifyDataSetChanged();

            // Очищаем поля
            clearFields();

            Toast.makeText(this, "Элемент добавлен", Toast.LENGTH_SHORT).show();
        });

        // Кнопка Read - чтение элемента по ID
        btnRead.setOnClickListener(v -> {
            String idStr = etID.getText().toString().trim();

            if (idStr.isEmpty()) {
                Toast.makeText(this, "Введите ID", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int id = Integer.parseInt(idStr);
                if (id >= 0 && id < dataList.size()) {
                    // Показываем элемент в полях
                    ItemData item = dataList.get(id);
                    etName.setText(item.name);
                    etEmail.setText(item.email);
                    currentPosition = id;
                } else {
                    Toast.makeText(this, "ID вне диапазона (0-" + (dataList.size()-1) + ")", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Некорректный ID", Toast.LENGTH_SHORT).show();
            }
        });

        // Кнопка Update - обновление элемента
        btnUpdate.setOnClickListener(v -> {
            if (currentPosition == -1) {
                Toast.makeText(this, "Сначала выберите элемент", Toast.LENGTH_SHORT).show();
                return;
            }

            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            // Валидация имени
            if (name.isEmpty()) {
                Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
                return;
            }

            // Валидация email
            if (email.isEmpty()) {
                Toast.makeText(this, "Введите email", Toast.LENGTH_SHORT).show();
                return;
            }

            // Проверка формата email
            if (!isValidEmail(email)) {
                Toast.makeText(this, "Введите корректный email", Toast.LENGTH_SHORT).show();
                return;
            }

            // Получаем текущий элемент
            ItemData currentItem = dataList.get(currentPosition);

            // Проверяем, изменился ли email
            boolean emailChanged = !currentItem.email.equals(email);

            // Если email изменился, проверяем его уникальность
            if (emailChanged && isEmailExists(email, currentPosition)) {
                Toast.makeText(this, "Пользователь с таким email уже существует", Toast.LENGTH_LONG).show();
                return;
            }

            // Обновляем только то, что изменилось
            boolean changed = false;

            if (!currentItem.name.equals(name)) {
                currentItem.name = name;
                changed = true;
            }

            if (emailChanged) {
                currentItem.email = email;
                changed = true;
            }

            if (changed) {
                // Обновляем адаптер
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Элемент обновлен", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Нет изменений", Toast.LENGTH_SHORT).show();
            }

            // Очищаем поля и сбрасываем позицию
            clearFields();
            currentPosition = -1;
        });

        // Кнопка Delete - удаление элемента
        btnDelete.setOnClickListener(v -> {
            if (currentPosition == -1) {
                Toast.makeText(this, "Сначала выберите элемент", Toast.LENGTH_SHORT).show();
                return;
            }

            // Удаляем элемент
            dataList.remove(currentPosition);
            adapter.notifyDataSetChanged();

            // Очищаем поля и сбрасываем позицию
            clearFields();
            currentPosition = -1;

            Toast.makeText(this, "Элемент удален", Toast.LENGTH_SHORT).show();
        });

        // Кнопка Clear - очистка всех полей
        btnClear.setOnClickListener(v -> {
            clearFields();
            currentPosition = -1;
            Toast.makeText(this, "Поля очищены", Toast.LENGTH_SHORT).show();
        });
    }

    private void clearFields() {
        etID.setText("");
        etName.setText("");
        etEmail.setText("");
    }
}