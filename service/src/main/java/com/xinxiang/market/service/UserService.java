package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.dto.ProfileRequest;
import com.xinxiang.market.domain.dto.RegisterRequest;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.domain.entity.UserEntity;
import com.xinxiang.market.domain.enums.UserRole;
import com.xinxiang.market.domain.vo.UserVO;
import com.xinxiang.market.mapper.MerchantShopMapper;
import com.xinxiang.market.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final MerchantShopMapper shopMapper;
    private final PasswordEncoder passwordEncoder;

    public UserEntity findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, username)
                .last("LIMIT 1"));
    }

    public UserEntity require(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    public UserEntity createCustomer(RegisterRequest request) {
        if (findByUsername(request.getUsername()) != null) {
            throw new BusinessException(ResultCode.CONFLICT, "用户名已存在");
        }
        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName().trim());
        user.setPhone(request.getPhone());
        user.setRole(UserRole.CUSTOMER.name());
        user.setStatus("ACTIVE");
        user.setDeleted(0);
        userMapper.insert(user);
        return user;
    }

    public UserVO profile(Long id) {
        return toVO(require(id));
    }

    public UserVO updateProfile(Long id, ProfileRequest request) {
        UserEntity user = require(id);
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        userMapper.updateById(user);
        return toVO(user);
    }

    public PageResult<UserVO> pageAdmin(int page, int size, String keyword, String role, String status) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<UserEntity>()
                .orderByDesc(UserEntity::getCreatedAt);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(q -> q.like(UserEntity::getUsername, keyword)
                    .or().like(UserEntity::getRealName, keyword)
                    .or().like(UserEntity::getPhone, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(UserEntity::getRole, role);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(UserEntity::getStatus, status);
        }
        PageHelper.startPage(page, size);
        List<UserEntity> users = userMapper.selectList(wrapper);
        PageInfo<UserEntity> info = new PageInfo<>(users);
        return new PageResult<>(users.stream().map(this::toVO).collect(Collectors.toList()),
                info.getTotal(), page, size);
    }

    public void changeStatus(Long id, String status, Long operatorId) {
        if (id.equals(operatorId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能修改自己的账号状态");
        }
        UserEntity user = require(id);
        if (!"ACTIVE".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户状态不合法");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    public List<Long> adminIds() {
        return userMapper.selectList(new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getRole, UserRole.ADMIN.name())
                        .eq(UserEntity::getStatus, "ACTIVE"))
                .stream().map(UserEntity::getId).collect(Collectors.toList());
    }

    public Map<Long, UserEntity> mapByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(ids.stream().filter(java.util.Objects::nonNull)
                        .distinct().collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(UserEntity::getId, Function.identity()));
    }

    public UserVO toVO(UserEntity user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setAvatar(user.getAvatar());
        if (UserRole.SELLER.name().equals(user.getRole())) {
            MerchantShop shop = shopMapper.selectOne(new LambdaQueryWrapper<MerchantShop>()
                    .eq(MerchantShop::getSellerId, user.getId())
                    .last("LIMIT 1"));
            if (shop != null) {
                vo.setShopId(shop.getId());
                vo.setShopName(shop.getName());
            }
        }
        return vo;
    }
}
