package com.qiu.optimization;

public class RandomDispatchStrategy implements DispatchStrategy{

    @Override
    public SubReactor choose(SubReactor[] subReactors) {
        if (subReactors == null || subReactors.length == 0) {
            return null;
        }
        int randomIndex = (int) (Math.random() * subReactors.length);
        return subReactors[randomIndex];
    }
}
