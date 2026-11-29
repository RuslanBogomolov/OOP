package ru.nsu.bogomolov;

import java.util.Objects;

/**
 * Один вид контроля из учебного плана.
 *
 * @param subject название дисциплины, одинаковое во всех её семестрах
 * @param semester номер семестра, начиная с первого
 * @param type вид контроля
 * @param number порядковый номер среди контролей того же вида по этой дисциплине за семестр
 */
public record Assessment(String subject, int semester, ControlType type, int number) {
    /**
     * Создаёт запись учебного плана.
     *
     * @param subject название дисциплины
     * @param semester номер семестра
     * @param type вид контроля
     * @param number порядковый номер контроля внутри его вида
     * @throws IllegalArgumentException если номер семестра или контроля меньше единицы
     * @throws NullPointerException если название или вид контроля равны {@code null}
     */
    public Assessment {
        Objects.requireNonNull(subject);
        Objects.requireNonNull(type);
        if (semester < 1) {
            throw new IllegalArgumentException("Номер семестра должен быть положительным");
        }
        if (number < 1) {
            throw new IllegalArgumentException("Номер контроля должен быть положительным");
        }
    }

    /**
     * Создаёт первый контроль указанного вида по дисциплине в семестре.
     *
     * @param subject название дисциплины
     * @param semester номер семестра
     * @param type вид контроля
     */
    public Assessment(String subject, int semester, ControlType type) {
        this(subject, semester, type, 1);
    }
}
