package com.pro.proservice.controller;

import com.pro.proservice.service.UserServiceImpl;
import com.pro.proservice.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {
    @Autowired
    UserServiceImpl userService;

    /**
     * 添加用户
     */
    @RequestMapping(value = "/addUser", method = RequestMethod.POST)
    public String addUser(@RequestParam("uname") String uname,
                          @RequestParam("password") String password) {
        try {
            userService.addUser(uname, password);
            return Result.success("添加用户成功");
        } catch (Exception e) {
            return Result.error("添加用户失败：" + e.getMessage());
        }
    }

    /**
     * 删除用户
     */
    @RequestMapping(value = "/delUser", method = RequestMethod.DELETE)
    public String delUser(@RequestParam("uname") String uname) {
        try {
            userService.delUserByName(uname);
            return Result.success("删除用户成功");
        } catch (Exception e) {
            return Result.error("删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户
     */
    @RequestMapping(value = "/updateUser", method = RequestMethod.PUT)
    public String updateUser(@RequestParam("uname") String uname,
                             @RequestParam("password") String password) {
        try {
            userService.updateUserByName(uname, password);
            return Result.success("更新用户成功");
        } catch (Exception e) {
            return Result.error("更新用户失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户
     */
    @RequestMapping(value = "/findUser/{uname}", method = RequestMethod.GET)
    public String findUserByUname(@PathVariable("uname") String uname) {
        try {
            Object list = userService.findUserByName(uname);

            // 判断结果是否为空
            if (list == null || (list instanceof List && ((List<?>) list).isEmpty())) {
                return Result.notFound("未查询到用户");
            }

            return Result.success("查询用户成功", list);
        } catch (Exception e) {
            return Result.error("查询用户失败：" + e.getMessage());
        }
    }
}