package com.qiu.optimization;

/*
* 工人队列，决定用什么工人*/
public interface DispatchStrategy {
    SubReactor choose(SubReactor[] subReactors);
}
