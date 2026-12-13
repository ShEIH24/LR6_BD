public record Student(int id, String name, int age, String groupName) {

    // вывод студента одной строкой
    @Override
    public String toString() {
        return String.format("%-3d %-20s возраст: %-3d группа: %s", id, name, age, groupName);
    }
}