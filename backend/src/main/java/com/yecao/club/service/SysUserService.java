package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.SysUser;
import com.yecao.club.mapper.SysUserMapper;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 用户业务逻辑层
 */
@Service
public class SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户信息，失败返回null
     */
    public SysUser login(String username, String password) {
        // 根据用户名查询用户
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            return null;
        }
        // 校验密码（MD5加密后比对）
        if (!user.getPassword().equals(DigestUtils.md5Hex(password))) {
            return null;
        }
        // 校验账号状态
        if (user.getStatus() != 1) {
            return null;
        }
        // 返回用户信息时清除密码
        user.setPassword(null);
        return user;
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册成功返回true
     */
    public boolean register(SysUser user) {
        SysUser existing = sysUserMapper.findByUsername(user.getUsername());
        if (existing != null) {
            return false;
        }
        user.setPassword(DigestUtils.md5Hex(user.getPassword()));
        user.setRoleId(3L);
        user.setStatus(1);
        if (user.getGender() == null) user.setGender(0);
        if (user.getMemberLevel() == null) user.setMemberLevel(0);
        if (user.getPoints() == null) user.setPoints(0);
        if (user.getBalance() == null) user.setBalance(BigDecimal.ZERO);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        sysUserMapper.insert(user);
        return true;
    }

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param username 用户名（模糊查询）
     * @param phone 手机号（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    public PageResult<SysUser> findList(Integer pageNum, Integer pageSize, String username, String phone, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findList(username, phone, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 新增用户（密码为空时默认设置为123456）
     * @param user 用户信息
     */
    public void insert(SysUser user) {
        if (sysUserMapper.findByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        String password = (user.getPassword() != null && !user.getPassword().isEmpty()) ? user.getPassword() : "123456";
        user.setPassword(DigestUtils.md5Hex(password));
        if (user.getGender() == null) user.setGender(0);
        if (user.getMemberLevel() == null) user.setMemberLevel(0);
        if (user.getPoints() == null) user.setPoints(0);
        if (user.getBalance() == null) user.setBalance(BigDecimal.ZERO);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        sysUserMapper.insert(user);
    }

    /**
     * 更新用户信息
     * @param user 用户信息
     */
    public void update(SysUser user) {
        user.setUpdateTime(new Date());
        sysUserMapper.update(user);
    }

    /**
     * 根据ID删除用户
     * @param id 用户ID
     */
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
    }

    /**
     * 修改密码
     * @param id 用户ID
     * @param oldPwd 旧密码
     * @param newPwd 新密码
     * @return 修改成功返回true
     */
    public boolean updatePassword(Long id, String oldPwd, String newPwd) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            return false;
        }
        // 校验旧密码
        if (!user.getPassword().equals(DigestUtils.md5Hex(oldPwd))) {
            return false;
        }
        // 更新为新密码（MD5加密）
        sysUserMapper.updatePassword(id, DigestUtils.md5Hex(newPwd));
        return true;
    }

    /**
     * 更新用户头像
     * @param id 用户ID
     * @param avatar 头像路径
     */
    public void updateAvatar(Long id, String avatar) {
        sysUserMapper.updateAvatar(id, avatar);
    }

    /**
     * 统计用户总数
     * @return 用户总数
     */
    public int countTotal() {
        return sysUserMapper.countTotal();
    }

    /**
     * 按会员等级统计用户数
     * @return 统计结果列表
     */
    public List<Map<String, Object>> countByMemberLevel() {
        return sysUserMapper.countByMemberLevel();
    }

    /**
     * 分页查询会员列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param username 用户名（模糊查询）
     * @param memberLevel 会员等级
     * @return 分页结果
     */
    public PageResult<SysUser> findMemberList(Integer pageNum, Integer pageSize, String username, Integer memberLevel) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findMemberList(username, memberLevel);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 根据角色ID查询用户列表
     * @param roleId 角色ID
     * @return 用户列表
     */
    public List<SysUser> findByRoleId(Long roleId) {
        return sysUserMapper.findByRoleId(roleId);
    }

    /**
     * 分页查询指定角色的用户列表（用于员工管理）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param roleId 角色ID
     * @param username 用户名（模糊查询）
     * @param phone 手机号（模糊查询）
     * @return 分页结果
     */
    public PageResult<SysUser> findByRoleId(Integer pageNum, Integer pageSize, Long roleId, String username, String phone) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findByRoleIdWithSearch(roleId, username, phone);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 重置用户密码（默认重置为123456）
     * @param id 用户ID
     */
    public void resetPassword(Long id) {
        sysUserMapper.updatePassword(id, DigestUtils.md5Hex("123456"));
    }

    /**
     * 设置/修改支付密码
     * @param id 用户ID
     * @param loginPassword 登录密码（验证身份）
     * @param payPassword 新支付密码
     */
    public void setPayPassword(Long id, String loginPassword, String payPassword) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(DigestUtils.md5Hex(loginPassword))) {
            throw new RuntimeException("登录密码验证失败");
        }
        sysUserMapper.updatePayPassword(id, DigestUtils.md5Hex(payPassword));
    }

    /**
     * 验证支付密码
     */
    public boolean verifyPayPassword(Long id, String payPassword) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null || user.getPayPassword() == null) {
            return false;
        }
        return user.getPayPassword().equals(DigestUtils.md5Hex(payPassword));
    }

    /**
     * 充值余额
     */
    public void recharge(Long id, BigDecimal amount, String payPassword) {
        if (amount.compareTo(BigDecimal.ONE) < 0) {
            throw new RuntimeException("充值金额不能小于1元");
        }
        if (amount.compareTo(new BigDecimal("50000")) > 0) {
            throw new RuntimeException("单次充值不能超过50000元");
        }
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPayPassword() == null) {
            throw new RuntimeException("请先设置支付密码");
        }
        if (!user.getPayPassword().equals(DigestUtils.md5Hex(payPassword))) {
            throw new RuntimeException("支付密码错误");
        }
        sysUserMapper.addBalance(id, amount);
    }

    /**
     * 扣减余额（支付）
     */
    public void deductBalance(Long id, BigDecimal amount) {
        int rows = sysUserMapper.deductBalance(id, amount);
        if (rows == 0) {
            throw new RuntimeException("余额不足");
        }
    }

    /**
     * 退款（增加余额）
     */
    public void refundBalance(Long id, BigDecimal amount) {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            sysUserMapper.addBalance(id, amount);
        }
    }
}
