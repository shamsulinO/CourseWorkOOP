package controller;

import java.time.LocalDate;
import java.util.UUID;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import model.DatabaseManager;
import model.StudentVisa;
import model.WorkVisa;
import model.Applicant;

public class MainController {

    @FXML private TextField searchName, searchVisa;
    @FXML private TextArea outputArea;

    @FXML private TextField firstName, lastName, passport, email, phone, nation;
    @FXML private TextArea outputArea2;

    @FXML private TextField visaName, visaType, duration, optional1, optional2;
    @FXML private TextArea outputArea3;

    @FXML private TextField editName, newEmail, newPhone, newPass;
    @FXML private TextArea outputArea4;

    @FXML private TextField delName, delVisa;
    @FXML private TextArea outputArea5;

    public void searchApplicants() {
        outputArea.setText(DatabaseManager.findApplicantsFX(
                searchName.getText().trim(),
                searchVisa.getText().trim()
        ));
    }

    public void addApplicant() {
        if (firstName.getText().trim().isEmpty() || lastName.getText().trim().isEmpty() ||
                passport.getText().trim().isEmpty() || email.getText().trim().isEmpty() ||
                phone.getText().trim().isEmpty() || nation.getText().trim().isEmpty()) {
            outputArea2.setText("Ошибка: необходимо заполнить все обязательные поля (Имя, Фамилия, Паспорт, Email, Номер, Страну)");
            return;
        }

        Applicant a = new Applicant(
                0,
                firstName.getText().trim(),
                lastName.getText().trim(),
                passport.getText().trim(),
                nation.getText().trim(),
                email.getText().trim(),
                phone.getText().trim()
        );

        outputArea2.setText(DatabaseManager.addApplicantFX(a));
    }

    public void addVisa() {
        int applicantId = 0;
        if (visaName.getText().trim().isEmpty() || visaType.getText().trim().isEmpty() ||
                duration.getText().trim().isEmpty()) {
            outputArea3.setText("Ошибка: необходимо заполнить все обязательные поля (Имя заявителя, Тип визы, Продолжительность)");
            return;
        }

        try {
            outputArea3.setText(DatabaseManager.addVisaFX(
                    visaName.getText().trim(),
                    visaType.getText().trim(),
                    duration.getText().trim()
            ));

            if ("Студенческая".equals(visaType.getText().trim())) {
                new StudentVisa(
                        UUID.randomUUID(),
                        applicantId,
                        visaType.getText().trim(),
                        LocalDate.now(),
                        optional1.getText().trim(),
                        optional2.getText().trim()
                );
            }

            if ("Рабочая".equals(visaType.getText().trim())) {
                new WorkVisa(
                        UUID.randomUUID(),
                        applicantId,
                        visaType.getText().trim(),
                        LocalDate.now(),
                        optional1.getText().trim(),
                        optional2.getText().trim()
                );
            }

            if ("Туристическая".equals(visaType.getText().trim())) {
                new WorkVisa(
                        UUID.randomUUID(),
                        applicantId,
                        visaType.getText().trim(),
                        LocalDate.now(),
                        optional1.getText().trim(),
                        optional2.getText().trim()
                );
            }

        } catch (NumberFormatException e) {
            outputArea3.setText("Ошибка: поле 'Продолжительность' должно быть числом");
        }
    }

    public void editApplicant() {
        if (editName.getText().trim().isEmpty()) {
            outputArea4.setText("Ошибка: укажите имя и фамилию заявителя для редактирования");
            return;
        }

        String emailVal = newEmail.getText().trim();
        String phoneVal = newPhone.getText().trim();
        String passVal = newPass.getText().trim();

        if (emailVal.isEmpty() && phoneVal.isEmpty() && passVal.isEmpty()) {
            outputArea4.setText("Ошибка: введите хотя бы одно новое значение (Email, Телефон или паспорт)");
            return;
        }

        outputArea4.setText(DatabaseManager.editApplicantFX(
                editName.getText().trim(),
                emailVal.isEmpty() ? null : emailVal,
                phoneVal.isEmpty() ? null : phoneVal,
                passVal.isEmpty() ? null : passVal
        ));
    }

    public void deleteVisa() {
        if (delName.getText().trim().isEmpty() || delVisa.getText().trim().isEmpty()) {
            outputArea5.setText("Ошибка: необходимо указать имя заявителя и тип визы для удаления");
            return;
        }

        outputArea5.setText(DatabaseManager.deleteVisaFX(
                delName.getText().trim(),
                delVisa.getText().trim()
        ));
    }
}
