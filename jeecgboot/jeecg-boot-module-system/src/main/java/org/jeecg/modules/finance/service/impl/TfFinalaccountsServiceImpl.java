package org.jeecg.modules.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.finance.entity.TfFinalaccounts;
import org.jeecg.modules.finance.mapper.TfFinalaccountsMapper;
import org.jeecg.modules.finance.service.ITfFinalaccountsService;
import org.jeecg.modules.system.util.BigDecimalUtil;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * @Description: 决算
 * @Author: jeecg-boot
 * @Date:   2021-04-18
 * @Version: V1.0
 */
@Service
public class TfFinalaccountsServiceImpl extends ServiceImpl<TfFinalaccountsMapper, TfFinalaccounts> implements ITfFinalaccountsService {


    @Override
    public void updateAmount(String company, String project, String subject, Integer year, Date createTime, BigDecimal money, boolean isplus){
        QueryWrapper<TfFinalaccounts> wappper = new QueryWrapper();
        wappper.eq("company",company);
        wappper.eq("tffa_project",project);
        wappper.eq("tffa_subject",subject);
        wappper.eq("tffa_year",year);
        TfFinalaccounts account = getOne(wappper);
        GregorianCalendar calendar = new GregorianCalendar();
        String month =  getMonth(calendar, createTime);
        BigDecimal amount = BigDecimal.ZERO;

        if(month.equals("1")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaJan(amount);
        }
        if(month.equals("2")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaFeb(amount);
        }
        if(month.equals("3")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaMar(amount);
        }
        if(month.equals("4")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaApr(amount);
        }
        if(month.equals("5")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaMar(amount);
        }
        if(month.equals("6")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaJun(amount);
        }
        if(month.equals("7")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaJul(amount);
        }
        if(month.equals("8")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaAug(amount);
        }
        if(month.equals("9")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaSep(amount);
        }
        if(month.equals("10")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaOct(amount);
        }
        if(month.equals("11")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaNov(amount);
        }
        if(month.equals("12")){
            if(isplus){
                amount = BigDecimalUtil.safeAdd(account.getTffaJan(), money);
            }else{
                amount = BigDecimalUtil.safeSubtract(account.getTffaJan(), money);
            }
            account.setTffaDec(amount);
        }
        BigDecimal total = BigDecimal.ZERO;
        if(isplus){
            total = BigDecimalUtil.safeAdd(account.getTffaTotal(), money);
        }else{
            total = BigDecimalUtil.safeSubtract(account.getTffaTotal(), money);
        }
        account.setTffaTotal(total);
        updateById(account);
    }

    private String getMonth(GregorianCalendar calendar, Date date){
        if(date == null){
            return DateUtils.getMonth() + "";
        }
        calendar.setTime(date);
        return (calendar.get(Calendar.MONTH)+1) + "";
    }

}
