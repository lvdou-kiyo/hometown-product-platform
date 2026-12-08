package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.dto.AddressRequest;
import com.xinxiang.market.domain.entity.UserAddress;
import com.xinxiang.market.domain.vo.AddressVO;
import com.xinxiang.market.mapper.UserAddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final UserAddressMapper addressMapper;

    public List<AddressVO> list(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getDefaultFlag)
                        .orderByDesc(UserAddress::getCreatedAt))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Transactional
    public AddressVO create(Long userId, AddressRequest request) {
        if (Boolean.TRUE.equals(request.getDefaultFlag())) {
            clearDefault(userId);
        }
        UserAddress address = new UserAddress();
        copy(request, address);
        address.setUserId(userId);
        addressMapper.insert(address);
        return toVO(address);
    }

    @Transactional
    public AddressVO update(Long id, Long userId, AddressRequest request) {
        UserAddress address = requireOwned(id, userId);
        if (Boolean.TRUE.equals(request.getDefaultFlag())) {
            clearDefault(userId);
        }
        copy(request, address);
        addressMapper.updateById(address);
        return toVO(address);
    }

    public void delete(Long id, Long userId) {
        requireOwned(id, userId);
        addressMapper.deleteById(id);
    }

    public UserAddress requireOwned(Long id, Long userId) {
        UserAddress address = addressMapper.selectById(id);
        if (address == null || !userId.equals(address.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "收货地址不存在");
        }
        return address;
    }

    private void clearDefault(Long userId) {
        addressMapper.update(null, new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getDefaultFlag, 0));
    }

    private void copy(AddressRequest request, UserAddress address) {
        address.setReceiverName(request.getReceiverName());
        address.setPhone(request.getPhone());
        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setDetail(request.getDetail());
        address.setDefaultFlag(Boolean.TRUE.equals(request.getDefaultFlag()) ? 1 : 0);
    }

    public AddressVO toVO(UserAddress address) {
        AddressVO vo = new AddressVO();
        vo.setId(address.getId());
        vo.setReceiverName(address.getReceiverName());
        vo.setPhone(address.getPhone());
        vo.setProvince(address.getProvince());
        vo.setCity(address.getCity());
        vo.setDistrict(address.getDistrict());
        vo.setDetail(address.getDetail());
        vo.setDefaultFlag(address.getDefaultFlag() != null && address.getDefaultFlag() == 1);
        vo.setFullAddress(address.getProvince() + address.getCity()
                + address.getDistrict() + address.getDetail());
        return vo;
    }
}
