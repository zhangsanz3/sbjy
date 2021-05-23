package org.jeecg.modules.finance.mapper;

import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.vo.TfLoanPage;
import org.jeecg.modules.finance.vo.TfNuclearAccountsPage;
import org.jeecg.modules.finance.vo.TfReimbursementPage;
import org.jeecg.modules.flow.entity.TsFlowformtask;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.entity.SysUser;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface FinanceMapper {

    String getrojectCode(String projectid);

    String companyShortName(String companyid);

    String getsysCategory(String id);

    TfContractManagement getConstractManager(String contractNum);

    TfApply getApplyByNum(String applyNum);


    List<String> getCashierId(String companyid, String cashier);

    String getgbmfzr(String userid);

    List<String> getuserdep(String userid);

    void saveflowing(TfFinanceFlowing flowing);

    List<BigDecimal> getLoanFlowingByContractNum(String contractid);

    List<BigDecimal> getReimbursementFlowingByContractNum(String contractid);

    String getUserIdByCreateBy(String username);

    List<String> getRealnameAndDepidByJobCode(String jobcode, String company);

    List<BigDecimal> getLoanFlowingByApplyNum(String id);

    List<BigDecimal> getReimbursementFlowingByApplyNum(String id);

    List<BigDecimal> getSurAmountByApplyNum(String num);

    List<BigDecimal> getSurAmountByContractNum(String num);

    String getApplyNumByContractNum(String num);

    List<DictModel> getDictByCode(String code);

    List<TfContract> getContractByNum(String num);

    List<SysUser> getAllUser();

    List<SysDepart> getAllcompany();

    List<TfFinanceRelationship> getpartb();

    List<TfProject> getproject();

    void savebillmsg(TfBillmsg msg);

    void savePending(TfFinancePending pending);

    List<String> getacpersion(String contractusertype);

    TfContract getContractByApplyNum(String applynum);

    List<TfCostobject> getcostobj(String tfcProjectnum);

    List<TfLoan> getLoanByContractNum(String contractnum);

    List<TfReimbursement> getRByContractNum(String contractnum);

    List<TfNuclearAccounts> getAByContractNum(String contractnum);

    List<TfFinanceDeduction> getDeductionByContract(String contractnum);

    List<TfLoan> getLoanByApplyNum(String applynum);

    List<TfReimbursement> getRByApplyNum(String applynum);

    List<TfNuclearAccounts> getAByApplyNum(String applynum);

    List<TfFinanceSettlement> getStatement(String contractnum);

    List<TfCostobject> getLoanAmountByCostAndContractNum(String contractnum, String tfcoName);

    List<TfCostobject> getRAmountByCostAndContractNum(String contractnum, String tfcoName);

    List<TfCostobject> queryCostByCostAndContractNum(String contractnum, String costObj);

    List<Map<String, Object>> getContractCost(String id);

    void PendingUpdateCostByInfotypeId(Date date, String infotypeid);

    List<TfCostobject> getCostListUseNuclearAccounts(String contractnum, String tfcoName);

    Map queryEntity(String tab, String id);

    TfContractManagement getContractManage(String contractnum);

    void updatecontractmanage(String id, String code);

    TsFlowformtask getFlowFormTask(String infotypeid, String bsncode);

    List<TfFinanceSettlement> getStatementByApplyNum(String applynm);

    TfStandingBook getbookByContractNum(String contractnum);

    String queryattachement(String acepptanceshet);

    List<TfReimbursementPage> getReimbursementPage(int year);

    List<TfLoanPage> getloanPage(Integer year);

    List<TfNuclearAccountsPage> getclearPage(Integer year);

    List<TfFinanceContractless> getContractLess(String contractnum);
}
