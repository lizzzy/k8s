package com.pro.proservice.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pro.proservice.dao.UserDao;
import com.pro.proservice.pojo.UserPojo;
import com.pro.proservice.utils.MD5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl {
    @Autowired
    UserDao userDao;

    /**
     * 添加用户
     */
    public void addUser(String uname, String password) {
        // MD5 加密密码
        String encryptedPassword = MD5Util.encrypt(password);
        userDao.insert(new UserPojo(null, uname, encryptedPassword));
    }

    /**
     * 根据ID删除用户
     */
    public void delUser(Integer id) {
        userDao.deleteById(id);
    }

    /**
     * 根据用户名删除用户（模糊匹配）
     */
    public void delUserByName(String uname) {
        userDao.delete(new QueryWrapper<UserPojo>().like("uname", uname));
    }

    /**
     * 根据用户名查询用户（模糊匹配）
     */
    public Object findUserByName(String uname) {
        List<UserPojo> pojos = userDao.selectList(new QueryWrapper<UserPojo>().like("uname", uname));
        pojos.forEach(item -> {
            System.out.println(item);
        });
        return pojos;
    }

    /**
     * 更新用户密码
     */
    public void updateUserByName(String uname, String password) {
        UserPojo pojo = userDao.selectOne(new QueryWrapper<UserPojo>().eq("uname", uname));
        if (pojo != null) {
            // MD5 加密密码
            String encryptedPassword = MD5Util.encrypt(password);
            pojo.setPassword(encryptedPassword);
            userDao.update(pojo, new QueryWrapper<UserPojo>().eq("uname", uname));
        } else {
            throw new RuntimeException("用户不存在");
        }
    }

    /**
     * 用户登录验证（新增）
     * @param uname 用户名
     * @param password 密码（明文）
     * @return 登录是否成功
     */
    public boolean login(String uname, String password) {
        UserPojo pojo = userDao.selectOne(new QueryWrapper<UserPojo>().eq("uname", uname));
        if (pojo == null) {
            return false;
        }
        // 验证密码
        return MD5Util.verify(password, pojo.getPassword());
    }
}