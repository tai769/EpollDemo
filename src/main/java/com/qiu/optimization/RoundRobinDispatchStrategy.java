package com.qiu.optimization;

public class RoundRobinDispatchStrategy implements DispatchStrategy{
    private  int index  = 0;
    @Override
    public SubReactor choose(SubReactor[] subReactors) {
        if (subReactors == null || subReactors.length == 0){
            return null;
        }

        //轮询选择
        SubReactor chosen = subReactors[index];
        if (++index == subReactors.length){
            index = 0;
        }
        return chosen;
    }
}
