package mms.model;

public class RegularMember extends Member {

    public RegularMember(String id, String firstName, String lastName,
                         double baseMonthlyFee, Performance performance) {
        super(id, firstName, lastName, baseMonthlyFee, performance);
    }

    @Override
    public double calculateFee() {
        double fee = getBaseMonthlyFee();
        Performance p = getPerformance();
        if (p != null && p.isGoalAchieved()) {
            double discountPct = 0.10 + Math.max(0, p.getRating() - 3) * 0.01;
            fee *= (1.0 - discountPct);
        }
        return Math.max(0, Math.round(fee * 100) / 100.0);
    }
}
