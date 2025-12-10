package be.kdg.java.testClasses.cashInterception;

import be.kdg.java.interception.cach.annotations.Cacheable;
import be.kdg.java.dependency.annotations.Component;

@Component
public class TestCache1 {

    @Cacheable
    public CacheMoney calcMoney(int amount) {
        return new CacheMoney(amount);
    }
}
