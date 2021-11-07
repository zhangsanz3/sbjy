package org.jeecg.modules.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.vo.TfLoanPage;
import org.jeecg.modules.finance.vo.TfNuclearAccountsPage;
import org.jeecg.modules.finance.vo.TfReimbursementPage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface IFinanceService {

    /**
     * 得到编号
     * @param bsncode
     * @param companyid
     * @param projectid
     * @param size
     */
    public String getNumX(String bsncode, String companyid, String projectid, String size) ;

    String getprojectCode(String projectid);

    /**
     * 公司id得到简称
     * @param companyid
     * @return
     */
    String companyShortName(String companyid);

//    String getFlowKeyByContractNum(String contractNum, String bsncode);

    String getFlowKeyByApplyNum(String applyNum, String bsncode);

    boolean isoutplan(String planstatus);

    TfApply getApplyByNum(String applyNum);

    TfContract getContractByNum(String contractnum);

    String getsysCategory(String id);

    String getNoApplyContractCode(String contractnum);

    String getFlowKey(String company, String tfaApplytype, String bsncode, boolean outplanfg);

    String OutPlanFlowKey(String company, String bsncode, String code);

    String getGroupFlowKey(String tfaApplytype, String bsncode);

    String GroupFlowKey(String code, String bsncode);

    //获取申请类型的的code
    String getApplyOneType(String applytype);

    String outplanCode(String bsncode, TfApply apply, String contractnum);

    List<String> getCashierId(String tflCompany);

    LoginUser getLoginUser();

    String getgbmfzr(String userid);

    void addFlowing(BigDecimal amount, String bsncode, String id, String company, String applynum, String contractnum, String username);

//    BigDecimal getLoanFlowingByContractNum(String contractid);
//
//    BigDecimal getReimbursementFlowingByContractNum(String contractid);
//
//    String getPurchaseDep(TfApply apply);

    String getPurchasePurchaseDep(TfApply apply);

    String getUserIdByCreateBy(String username);

//    BigDecimal getLoanFlowingByApplyNum(String id);

//    BigDecimal getReimbursementFlowingByApplyNum(String id);

    BigDecimal getSurAmountByApplyNum(String applynum);

    BigDecimal getSurAmountByContractNum(String contractnum);

    String getApplyNumByContractNum(String tfnaContractno);

    Map getDictByCode(String s);

    Map<String, String> getUserMap();

    Map<String, String> companyMap();

    Map<String, String> getpartBmap();

    Map<String, String> projectmap();

//    void cansee(QueryWrapper<?> queryWrapper);

    String getshortflowkey(String company, String bsncode);

    void tipmsg(String infotypeid, String num, String title, String createBy, String bsncode, String url);

    void addCashierTodo(BigDecimal amount, String bsncode, String companyid, String title, String num, String infotypeid);

    List<String> getacpersion(String contractusertype);

    String getapplytypeCode(String applytype);

    TfContract getContractByApplyNum(String applynum);

    BigDecimal getcostobj(String tfcProjectnum);

    BigDecimal getPaidByContractNum(String contractnum);

    BigDecimal getDeductionlist(String contractnum);

    BigDecimal getPaidByApplyNum(String applynum);

    BigDecimal getStatement(String contractnum, String applynm);

    BigDecimal getLoanAmountByCostAndContractNum(String contractnum, String tfcoName);

    BigDecimal getRAmountByCostAndContractNum(String contractnum, String tfcoName);

    List<TfCostobject> queryCostByCostAndContractNum(String contractnum, String costObj);

    List<Map<String, Object>> getContractCost(String id);

    TfCostobject setBookCost(TfCostobject cost, List<TfCostobject> costobj, TfContract contract, String infotypeid, BigDecimal decimal, String infotype);

    void PendingUpdateCostByInfotypeId(String tffpInfotypeid);

    BigDecimal getPaidByContractNumAndCostObj(String tfcProjectnum, String tfcoName);

    Map queryEntity(String tab, String id);

    List<TfReimbursement> getRByContractNum(String contractnum);

    String queryattachement(String acepptanceshet);

    List<TfReimbursementPage> getReimbursementPage(int year);

    List<TfLoanPage> getloanPage(Integer year);

    List<TfNuclearAccountsPage> getclearPage(Integer year);

    BigDecimal getContractLess(String contractnum);
}
