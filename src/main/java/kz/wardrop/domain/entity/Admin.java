package kz.wardrop.domain.entity;

/** Администратор магазина (из первого проекта). */
public class Admin extends User {

    public Admin(int id, String username, String passwordHash, String salt, String fullName) {
        super(id, username, passwordHash, salt, fullName);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String getRoleTitle() {
        return "Администратор";
    }

    @Override
    public double getDiscountRate() {
        return 0.0;
    }
}
