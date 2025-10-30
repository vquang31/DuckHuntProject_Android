//package com.example.duckhuntproject.CommonScripts;

import android.content.Context;
//
//public abstract class Singleton<T extends Singleton<T>> {
//
//    // volatile để đảm bảo visibility giữa các thread
//    private static volatile Singleton<?> instance;
//
//    @SuppressWarnings("unchecked")
//    public static <T extends Singleton<T>> T getInstance(Class<T> clazz, Context context) {
//        if (instance == null) { // check 1
//            synchronized (Singleton.class) {
//                if (instance == null) { // check 2
//                    try {
//                        // Tạo instance, ưu tiên constructor có Context nếu có
//                        try {
//                            instance = clazz.getDeclaredConstructor(Context.class)
//                                    .newInstance(context.getApplicationContext());
//                        } catch (NoSuchMethodException e) {
//                            // Nếu không có constructor(Context) thì gọi constructor mặc định
//                            instance = clazz.getDeclaredConstructor().newInstance();
//                        }
//                    } catch (Exception e) {
//                        throw new RuntimeException("Cannot create singleton instance of " + clazz.getSimpleName(), e);
//                    }
//                }
//            }
//        }
//        return (T) instance;
//    }
//
//    protected Singleton() {
//        if (instance != null) {
//            throw new IllegalStateException("Singleton already created!");
//        }
//    }
//}
