package org.jeecg.modules.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.finance.entity.TfFinalaccounts;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.system.util.BigDecimalUtil;

import java.math.BigDecimal;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * @Description: 决算
 * @Author: jeecg-boot
 * @Date:   2021-04-18
 * @Version: V1.0
 */
public interface ITfFinalaccountsService extends IService<TfFinalaccounts> {


    void updateAmount(String company, String project, String subject, Integer year, Date createTime, BigDecimal money, boolean isplus);
}
