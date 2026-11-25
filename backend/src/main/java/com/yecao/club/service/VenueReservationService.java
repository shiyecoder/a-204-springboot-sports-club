package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Venue;
import com.yecao.club.entity.VenueReservation;
import com.yecao.club.mapper.VenueMapper;
import com.yecao.club.mapper.VenueReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

@Service
public class VenueReservationService {

    @Autowired
    private VenueReservationMapper venueReservationMapper;
    @Autowired
    private VenueMapper venueMapper;
    @Autowired
    private SysUserService sysUserService;

    public PageResult<VenueReservation> findList(Integer pageNum, Integer pageSize, Long venueId, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<VenueReservation> list = venueReservationMapper.findList(venueId, userId, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    public VenueReservation findById(Long id) {
        return venueReservationMapper.findById(id);
    }

    /**
     * 用户预约场地（含支付和冲突检测）
     */
    @Transactional
    public void reserve(Long venueId, Long userId, Date startTime, Date endTime, String remark, String payPassword) {
        Venue venue = venueMapper.findById(venueId);
        if (venue == null) {
            throw new RuntimeException("场地不存在");
        }
        if (venue.getStatus() != 1) {
            throw new RuntimeException("该场地当前不可用");
        }
        if (startTime == null || endTime == null || !endTime.after(startTime)) {
            throw new RuntimeException("请选择正确的预约时间");
        }
        int conflict = venueReservationMapper.countConflict(venueId, startTime, endTime, null);
        if (conflict > 0) {
            throw new RuntimeException("该时间段已被预约，请选择其他时间");
        }
        long millis = endTime.getTime() - startTime.getTime();
        BigDecimal hours = new BigDecimal(millis).divide(new BigDecimal(3600000), 2, RoundingMode.CEILING);
        if (hours.compareTo(BigDecimal.ZERO) <= 0) {
            hours = BigDecimal.ONE;
        }
        BigDecimal feePerHour = venue.getFee() != null ? venue.getFee() : BigDecimal.ZERO;
        BigDecimal totalFee = feePerHour.multiply(hours).setScale(2, RoundingMode.HALF_UP);

        if (totalFee.compareTo(BigDecimal.ZERO) > 0) {
            if (!sysUserService.verifyPayPassword(userId, payPassword)) {
                throw new RuntimeException("支付密码错误");
            }
            sysUserService.deductBalance(userId, totalFee);
        }

        VenueReservation reservation = new VenueReservation();
        reservation.setVenueId(venueId);
        reservation.setUserId(userId);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setStatus(0);
        reservation.setAmount(totalFee);
        reservation.setRemark(remark);
        reservation.setCreateTime(new Date());
        reservation.setUpdateTime(new Date());
        venueReservationMapper.insert(reservation);
    }

    public void insert(VenueReservation reservation) {
        reservation.setCreateTime(new Date());
        reservation.setUpdateTime(new Date());
        venueReservationMapper.insert(reservation);
    }

    /**
     * 更新预约状态（含退款逻辑）
     */
    @Transactional
    public void update(VenueReservation reservation) {
        if (reservation.getStatus() != null && (reservation.getStatus() == 2 || reservation.getStatus() == 3)) {
            VenueReservation old = venueReservationMapper.findById(reservation.getId());
            if (old != null && old.getAmount() != null && old.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                if (old.getStatus() == 0 || old.getStatus() == 1) {
                    sysUserService.refundBalance(old.getUserId(), old.getAmount());
                }
            }
        }
        reservation.setUpdateTime(new Date());
        venueReservationMapper.update(reservation);
    }

    @Transactional
    public void deleteById(Long id) {
        VenueReservation old = venueReservationMapper.findById(id);
        if (old != null && old.getAmount() != null && old.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            if (old.getStatus() == 0 || old.getStatus() == 1) {
                sysUserService.refundBalance(old.getUserId(), old.getAmount());
            }
        }
        venueReservationMapper.deleteById(id);
    }

    public int countTotal() {
        return venueReservationMapper.countTotal();
    }
}
