package com.api.testdata;

import com.api.models.User;
import io.qameta.allure.Step;

public final class UserDataBuilder {

    private UserDataBuilder() {}

    @Step("Build create user request")
    public static User createUser() {
        return User.builder().name("morpheus").job("leader").build();
    }

    @Step("Build update user request")
    public static User updateUser() {
        return User.builder().name("morpheus").job("zion resident").build();
    }

    @Step("Build custom user: name={name}, job={job}")
    public static User customUser(String name, String job) {
        return User.builder().name(name).job(job).build();
    }
}
