package org.jeecg.modules.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.mapper.FinanceMapper;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.vo.TfLoanPage;
import org.jeecg.modules.finance.vo.TfNuclearAccountsPage;
import org.jeecg.modules.finance.vo.TfReimbursementPage;
import org.jeecg.modules.flow.entity.TsFlowformtask;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.util.BigDecimalUtil;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class IFinanceServiceImpl implements IFinanceService {

    @Autowired
    private FinanceMapper financeMapper;
    /**
     * 得到编号
     *
     * @param code
     * @param companyid
     * @param projectid
     * @param count
     */
    @Override
    public String getNumX(String code, String companyid, String projectid, String count) {
        String month = DateUtils.getMonth() +"";
        if(month.length() == 1){
            month = "0" + month;
        }
        return companyShortName(companyid) + "-" + (StringUtil.isEmpty(projectid)?"":getprojectCode(projectid) + "-" )+ code + "-" + DateUtils.getYear() + "-" + month + "-" + count;
    }

    @Override
    public  String getprojectCode(String projectid) {
        return financeMapper.getrojectCode(projectid);
    }

    @Override
    public String companyShortName(String companyid){

        return financeMapper.companyShortName(companyid);
    }


    /**
     *
     * @param contractNum
     * @param bsncode
     * @return
     */
//    @Override
//    public String getFlowKeyByContractNum(String contractNum, String bsncode){
//        TfContractManagement constractManager = financeMapper.getConstractManager(contractNum);
//        return getFlowKeyByApplyNum(constractManager.getTfcmApplynum(),bsncode);
//    }

    /**
     *
     * @param applyNum
     * @param bsncode
     * @return
     */
    @Override
    public String getFlowKeyByApplyNum(String applyNum, String bsncode){
       TfApply apply = getApplyByNum(applyNum);
       String  code = getApplyOneType(apply.getTfaApplytype());
       return getFlowKey(apply.getCompany(), code, bsncode, isoutplan(apply.getTfaPlan()));
    }

    /**
     *  没有计划是计划内
     * @param planstatus
     * @return
     */
    @Override
    public boolean isoutplan(String planstatus){
        if(StringUtil.isEmpty(planstatus)){
            return false;
        }
        if(planstatus.equals(Constants.PLAN_IN)){
            return false;
        }
        return true;
    }

    @Override
    public TfApply getApplyByNum(String applyNum) {
        return financeMapper.getApplyByNum(applyNum);
    }
    @Override
    public TfContract getContractByNum(String contractnum) {
        List<TfContract> list = financeMapper.getContractByNum(contractnum);
        for (TfContract contract : list) {
            if(contract.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
                return contract;
            }
        }
        if(list.size() > 0){
            return list.get(0);
        }
        return null;
    }
    /**
     * 获取flowkey
     * 适用于半截合同的借款和报销
     * 和正常的借款和报销
     *
     * =======================>借款使用的是报销的审批流
     * @param contract
     * @return
     */
//    @Override
//    public String getFlowKeyLoanOrReimbursement(TfContract contract, TfApply apply, String plantype){
//        //正常的审批流
//        if(apply != null){
//            return getFlowKey(apply, Constants.REIMBURSEMENT, null, plantype);
//        }
//
//        /**
//         *半截合同的借款和报销
//         */
//        //合同类型获取请示类型
//        String code = getNoApplyContractCode(contract.getTfcProjectnum());
//        String flowKey = null;
//        if(Constants.JT_COMPANY_ID.equals(contract.getTfcCompany())){//集团审批
//            String [] codearr = code.split(",");
//            if(codearr.length == 2 && codearr[1].equals(Constants.GZSB)){//集团的特殊审批流
//                return (Constants.JT_APPROVAL.replace("_","")+Constants.REIMBURSEMENT+codearr[1]).toLowerCase();
//            }
//            return (Constants.JT_APPROVAL.replace("_","")+Constants.REIMBURSEMENT).toLowerCase();
//        }
//        ///生成合同编码,没有计划外的审批
//        if (StringUtil.isNotEmpty(code)) {
//            String pCode = companyShortName(contract.getTfcCompany()).toLowerCase();
//            flowKey = pCode + Constants.REIMBURSEMENT + code.replace("_","");
//        }
//        if(StringUtil.isEmpty(flowKey)){
//            return "";
//        }
//        return flowKey.toLowerCase();
//    }

    /**
     * 获取数据字典 applyCode
     * @param id
     * @return
     */
    @Override
    public String getsysCategory(String id){
        return  financeMapper.getsysCategory(id);
    }

    @Override
    public String getNoApplyContractCode(String contractnum){
       TfContractManagement contractmanage = financeMapper.getContractManage(contractnum);
       String code = contractmanage.getTfcApplycode();
       if(StringUtil.isNotEmpty(code)){
           return code;
       }
       if(StringUtil.isNotEmpty(contractmanage.getTfcmApplynum())){
           TfApply apply = getApplyByNum(contractmanage.getTfcmApplynum());
           code  = getApplyOneType(apply.getTfaApplytype());
           contractmanage.setTfcApplycode(code);
           financeMapper.updatecontractmanage(contractmanage.getId(),code);
           return code;
       }
       Map<String, String> map = getDictByCode(Constants.CONTRACT_TYPE_DICT);
       code = map.get(contractmanage.getTfcmType()).replaceAll("_","").toLowerCase();
       return code;
    }
    /**
     * 审批流的key=>请示 ,合同, 借款, 核账, 报销
     * flowkey生成规则
     * 集团>计划外>普通
     * 公司简称 + 一级类型 + 二级分类
     *
     * @param company
     * @param applycode
     * @param bsncode
     * @return
     */
    @Override
    public String getFlowKey(String company, String applycode, String bsncode, boolean outplanfg) {
        if(Constants.JT_COMPANY_ID.equals(company)) {//集团审批
            return GroupFlowKey(applycode, bsncode);
        }
        if(outplanfg){//计划外审批流
            return OutPlanFlowKey(company, bsncode, applycode);
        }
        //计划内的=>默认的
        String flowkey = companyShortName(company) + bsncode + applycode;
        return flowkey.toLowerCase();
    }

    /**
     * 计划外审批流
     *
     * @param company
     * @param bsncode
     * @param code
     * @return
     */
    @Override
    public String OutPlanFlowKey(String company, String bsncode, String code){
        if(false) {
        	String flowkey = companyShortName(company) + bsncode + code;
        	return flowkey.toLowerCase();
        }else {
        	String flowkey = "outplan";
        	if(code.indexOf("gc")!=-1) {//工程类
        		if(bsncode.indexOf("contract")!=-1) {
        			flowkey += "gcht";
        		}else if(bsncode.indexOf("apply")!=-1) {
        			flowkey += "gcqs";
        		}else{
        			flowkey += "gcfk";
        		}
        	}else {
        		flowkey += "fy";
        	}
        	
        	return flowkey;
        }
        
    }
    /**
     * 集团审批流
     * @param tfaApplytype
     * @param bsncode
     * @return
     */
    @Override
    public String getGroupFlowKey(String tfaApplytype, String bsncode){
       String code = getApplyOneType(tfaApplytype);
        return GroupFlowKey(code, bsncode);
    }

    @Override
    public String GroupFlowKey(String code, String bsncode){
        if(code.equals(Constants.GZSB)){//集团的特殊审批流
            return (Constants.JT_APPROVAL.replace("_","")+bsncode+code).toLowerCase();
        }
        return Constants.JT_APPROVAL.replace("_","")+bsncode.toLowerCase();
    }

    //获取申请类型的的code
    @Override
    public String getApplyOneType(String applytype){
        String code_id = applytype.split(",")[1];
        String code =  financeMapper.getsysCategory(code_id);
        return code.replace("_","").toLowerCase();

    }




    @Override
    public String outplanCode(String bsncode, TfApply apply, String contractnum) {
        Map<String,String> outmap = getDictByCode(Constants.OTUPLAN_APPROVAL_DICT);//计划外审批流
        if (apply != null) {//
            String[] ids = apply.getTfaApplytype().split(",");
            String code = null;
            for (String id : ids) {
                code = financeMapper.getsysCategory(id);
                if (StringUtil.isNotEmpty(code)) {
                    break;
                }
            }
            String outplancode = Constants.OUTSIDE_THE_PLAN + bsncode + code.replaceAll("_","");
            return outmap.get(outplancode.toLowerCase());
        } else {
            String val = getNoApplyContractCode(contractnum);
            if (StringUtil.isNotEmpty(val)) {
                String outplancode = Constants.OUTSIDE_THE_PLAN  + bsncode + val.replaceAll("_","");
                return outmap.get(outplancode.toLowerCase());
            }
        }
        return null;
    }

    @Override
    public List<String> getCashierId(String companyid) {
        List<String> list = financeMapper.getCashierId(companyid,Constants.CASHIER);
        return list;
//        if(list.size()==0){
//            return "";
//        }
//        Random rand = new Random();
//        return list.get(rand.nextInt(list.size()));
    }

    @Override
    public LoginUser getLoginUser(){
        LoginUser sysUser = (org.jeecg.common.system.vo.LoginUser) SecurityUtils.getSubject().getPrincipal();
        return sysUser;
    }

    /**
     * 获取某个用户的部门负责人
     * @param userid
     * @return
     */
    @Override
    public String getgbmfzr(String userid){
        if(StringUtil.isEmpty(userid)){
            LoginUser sysUser = (org.jeecg.common.system.vo.LoginUser) SecurityUtils.getSubject().getPrincipal();
            userid = sysUser.getId();
        }
        List<String> departids = getuserdep(userid);
        if(departids.size()==0) {
        	return null;
        }

        String depuser = null;
        for (String depid : departids) {
            String duid = financeMapper.getgbmfzr(depid);
            if(StringUtil.isNotEmpty(duid)){
                depuser = duid;
                break;
            }
        }
        return depuser;
    }

    @Override
    public void addFlowing(BigDecimal amount, String bsncode, String id, String company, String applynum, String contractnum) {
        TfFinanceFlowing flowing = new TfFinanceFlowing();
        flowing.setId(UUID.randomUUID().toString().replaceAll("-",""));
        flowing.setCreateBy(getLoginUser().getUsername());
        flowing.setCreateTime(new Date());
        flowing.setTfffAmount(amount);
        flowing.setTfffBsncode(bsncode);
        flowing.setTfffInfotypeid(id);
        flowing.setTfffCompany(company);
        flowing.setTfffApplynum(applynum);
        flowing.setTfffContractnum(contractnum);
        financeMapper.saveflowing(flowing);
    }

    /**
     *  获取借款流水
     * @param contractid
     * @return
     */
//    @Override
//    public BigDecimal getLoanFlowingByContractNum(String contractid) {
//        List<BigDecimal> loanFlowingList = financeMapper.getLoanFlowingByContractNum(contractid);
//        BigDecimal all = BigDecimal.ZERO;
//        for (BigDecimal decimal: loanFlowingList) {
//            all = BigDecimalUtil.safeAdd(all,decimal);
//        }
//        return all;
//    }

    /**
     *
     * 获取报销流水
     * @param contractid
     * @return
     */
//    @Override
//    public BigDecimal getReimbursementFlowingByContractNum(String contractid) {
//        List<BigDecimal> loanFlowingList = financeMapper.getReimbursementFlowingByContractNum(contractid);
//        BigDecimal all = BigDecimal.ZERO;
//        for (BigDecimal decmal: loanFlowingList) {
//            all = BigDecimalUtil.safeAdd(all,decmal);
//        }
//        return all;
//    }

    /**
     * 推送部门=>
     * 获取这个用户的部门的领导
     * @param apply
     * @return
     */
//    @Override
//    public String getPurchaseDep(TfApply apply) {
//        return getgbmfzr(getUserIdByCreateBy(apply.getCreateBy()));
//    }

    /**
     * 获取某个公司的采购主管
     * @param apply
     * @return
     */
    @Override
    public String getPurchasePurchaseDep(TfApply apply) {
        List<String> users = getRealnameAndDepid(Constants.CGZG,apply.getCompany());;
        if(users == null || users.size() == 0){
            return "admin";
        }
        Random random = new Random();
        return users.get(random.nextInt(users.size()));
    }

    /**
     * 获取用户所在的部门
     * @param username
     * @return
     */
    public List<String> getuserdep(String username){
        return financeMapper.getuserdep(getUserIdByCreateBy(username));
    }

    /**
     * 通过用户username 得到用户id
     * @param username
     * @return
     */
    @Override
    public String getUserIdByCreateBy(String username){
        return financeMapper.getUserIdByCreateBy(username);
    }
//
//    @Override
//    public BigDecimal getLoanFlowingByApplyNum(String id) {
//        List<BigDecimal> loanFlowingList = financeMapper.getLoanFlowingByApplyNum(id);
//        BigDecimal all = BigDecimal.ZERO;
//        for (BigDecimal decimal: loanFlowingList) {
//            all = BigDecimalUtil.safeAdd(all,decimal);
//        }
//        return all;
//    }
//
//    @Override
//    public BigDecimal getReimbursementFlowingByApplyNum(String id) {
//        List<BigDecimal> loanFlowingList = financeMapper.getReimbursementFlowingByApplyNum(id);
//        BigDecimal all = BigDecimal.ZERO;
//        for (BigDecimal decimal: loanFlowingList) {
//            all = BigDecimalUtil.safeAdd(all,decimal);
//        }
//        return all;
//    }
//

    /**
     * 根据职务编码获取
     * realname,departid
     * @return
     */
    private List<String> getRealnameAndDepid(String jobcode,String company){
        return financeMapper.getRealnameAndDepidByJobCode(jobcode,company);
    }

    /**
     * 获取请示单据的剩余金额通过请示编号
     */
    @Override
    public BigDecimal getSurAmountByApplyNum(String applynum){
        BigDecimal all = BigDecimal.ZERO;
        List<BigDecimal> list = financeMapper.getSurAmountByApplyNum(applynum);
        if(list == null || list.size()==0){
            return all;
        }
        for (BigDecimal decimal : list) {
            all = BigDecimalUtil.safeAdd(all,decimal);
        }
        return  all;
    }

    /**
     * 获取合同单的剩余金额通过合同编号
     */
    @Override
    public BigDecimal getSurAmountByContractNum(String contractnum){
        BigDecimal all = BigDecimal.ZERO;
        List<BigDecimal> list = financeMapper.getSurAmountByContractNum(contractnum);
        if(list == null || list.size()==0){
            return all;
        }
        for (BigDecimal decimal : list) {
            all = BigDecimalUtil.safeAdd(all,decimal);
        }
        return  all;
    }

    /**
     * 通过合同编号获取请示编号
     * @return
     */
    @Override
    public String getApplyNumByContractNum(String num) {
        String applynum = financeMapper.getApplyNumByContractNum(num);
        if(StringUtil.isEmpty(applynum)){
            return "";
        }
        return  applynum;
    }

    /**
     * 获取数据字典
     * @return
     */
    @Override
    public Map getDictByCode(String code) {
        List<DictModel> list =  financeMapper.getDictByCode(code);
        Map<String,String> map = new HashMap<>();
        if(list == null || list.size() == 0){
            return map;
        }
        for (DictModel model: list) {
            map.put(model.getValue(),model.getText());
        }
        return map;
    }

    @Override
    public Map<String, String> getUserMap() {
       Map<String, String> map = new HashMap<>();
       List<SysUser>list =  financeMapper.getAllUser();
        for (SysUser user: list) {
            map.put(user.getRealname(),user.getUsername());
        }
        return map;
    }

    @Override
    public Map<String, String> companyMap() {
        Map<String, String> map = new HashMap<>();
        List<SysDepart> list = financeMapper.getAllcompany();
        for (SysDepart dep: list) {
            map.put(dep.getDepartName(),dep.getId());
        }
        return map;
    }

    @Override
    public Map<String, String> getpartBmap() {
        Map<String, String> map = new HashMap<>();
        List<TfFinanceRelationship> list = financeMapper.getpartb();
        for (TfFinanceRelationship partb : list) {
            map.put(partb.getCompany(),partb.getId());
        }
        return map;
    }

    @Override
    public Map<String, String> projectmap() {
        Map<String, String> map = new HashMap<>();
        List<TfProject> list = financeMapper.getproject();
        for (TfProject p : list) {
            map.put(p.getTfpFullname(),p.getId());
        }
        return map;
    }

//    @Override
//    public void cansee(QueryWrapper<?> queryWrapper) {
//        if(getLoginUser().getRealname().equals("admin")){
//            return;
//        }
//        queryWrapper.eq("create_by",getLoginUser().getUsername());
//    }

    @Override
    public String getshortflowkey(String company, String bsncode) {
        return (companyShortName(company) + bsncode).toLowerCase();
    }

    /**
     * 单据审批完提醒
     * @param infotypeid
     * @param num
     * @param title
     * @param createBy
     * @param bsncode
     * @param url
     */
    @Override
    public void tipmsg(String infotypeid, String num, String title, String createBy, String bsncode, String url){
       try{
           TfBillmsg msg = new TfBillmsg();
           msg.setId(UUID.randomUUID().toString().replaceAll("-",""));
           msg.setBsncode(bsncode);
           msg.setTfbInfotypeid(infotypeid);
           msg.setTfbUrl(url);
           msg.setTfbTitle(title);
           msg.setTfbContxt("您的单据审批完成,或有合同需要发起");
           msg.setTfbUser(createBy);
           msg.setTfbNum(num);
           msg.setTfbStatus(Constants.STATUS_TODO);
           financeMapper.savebillmsg(msg);
       }catch (Exception e){

       }
    }

    /**
     * 出纳待办
     */
    @Override
    public void addCashierTodo(BigDecimal amount, String bsncode, String companyid, String title, String num, String infotypeid){
        try{
            List<String> usernames = getCashierId(companyid);
            for (String username: usernames) {
                TfFinancePending pending = new TfFinancePending();
                pending.setId(UUID.randomUUID().toString().replaceAll("-",""));
                pending.setCreateBy(username);
                pending.setCreateTime(new Date());
                pending.setTffpAmount(amount);
                pending.setTffpBilltype(bsncode);
                pending.setTffpCompany(companyid);
                pending.setTffpUser(username);
                pending.setTffpStatus(Constants.STATUS_TODO);
                pending.setTffpTitle(title);
                pending.setTffpNum(num);
                pending.setTffpInfotypeid(infotypeid);
                Date approvalEndTime = new Date();
                try {
                    TsFlowformtask flowformtask = financeMapper.getFlowFormTask(infotypeid,bsncode);
                    if(flowformtask != null){
                        approvalEndTime = flowformtask.getCreateDate();
                    }
                }catch (Exception e){
                    approvalEndTime = new Date();
                }
                pending.setTffpApprovaletime(approvalEndTime);
                financeMapper.savePending(pending);
            }
        }catch (Exception e){

        }
    }

    @Override
    public List<String> getacpersion(String contractusertype) {
        return financeMapper.getacpersion(contractusertype);
    }
    /**
     * 获取请示类型的编码
     * @param applytype
     * @return
     */
    @Override
    public String getapplytypeCode(String applytype) {
        String codeid = applytype.split(",")[1];
        String code = getsysCategory(codeid);
        return code;
    }

    /**
     * 请示编号获取合同编号
     * @param applynum
     * @return
     */
    @Override
    public TfContract getContractByApplyNum(String applynum) {
        return financeMapper.getContractByApplyNum(applynum);
    }


    /**
     * 获取累计审核产值
     * @param tfcProjectnum
     * @return
     */
    @Override
    public BigDecimal getcostobj(String tfcProjectnum) {
        BigDecimal all = BigDecimal.ZERO;
        List<TfCostobject> list = financeMapper.getcostobj(tfcProjectnum);
        if(list == null || list.size() == 0){
            return all;
        }
        for (TfCostobject obj : list ) {
            all = BigDecimalUtil.safeAdd(all,obj.getTfcoMpval());
        }
        return all;


    }

    /**
     * 获取已付金额
     * @param contractnum
     * @return
     */
    @Override
    public BigDecimal getPaidByContractNum(String contractnum) {
        TfContract contract = getContractByNum(contractnum);
        if(StringUtil.isNotEmpty(contract.getTfcInclude()) && contract.getTfcInclude().equals("0")){//导入合同
            BigDecimal bookalready = getBookByContractNum(contractnum);
            return bookalready;
        }

        //获取所有的借款单
        List<TfLoan> loanlist = financeMapper.getLoanByContractNum(contractnum);
        BigDecimal ldecimal = BigDecimal.ZERO;
        for (TfLoan loan:loanlist) {
            ldecimal = BigDecimalUtil.safeAdd(ldecimal,loan.getTflAmount());
        }
        //获取所有的报销单
        List<TfReimbursement> Rlist = financeMapper.getRByContractNum(contractnum);
        BigDecimal rdecimal = BigDecimal.ZERO;
        for (TfReimbursement r:Rlist) {
            rdecimal = BigDecimalUtil.safeAdd(rdecimal,r.getTfrAmount());
        }
        //获取所有的核账单
        List<TfNuclearAccounts> Alist = financeMapper.getAByContractNum(contractnum);
        BigDecimal adecimal = BigDecimal.ZERO;
        for (TfNuclearAccounts a :Alist) {
            adecimal = BigDecimalUtil.safeAdd(adecimal,a.getTfnaAuditedamount());
        }
        //核账为 0
        if(adecimal.compareTo(BigDecimal.ZERO) == 0){
//        借款 + 报销
            return ldecimal.add(rdecimal);
        }
        //核账不为 0
//        借款 + 报销 - (借款 - 核账)
        BigDecimal sur = BigDecimalUtil.safeSubtract(false,ldecimal,adecimal);
        BigDecimal add = BigDecimalUtil.safeAdd(ldecimal,rdecimal);
        return BigDecimalUtil.safeSubtract(false,add,sur);
    }

    /**
     * 获取合同台账结算金额
     * @param contractnum
     * @return
     */
    private BigDecimal getBookByContractNum(String contractnum) {
        TfStandingBook book = financeMapper.getbookByContractNum(contractnum);
        if(book == null){
            return BigDecimal.ZERO;
        }
        return (book.getTfsbAmountpaid() == null) ?  BigDecimal.ZERO : book.getTfsbAmountpaid();
    }

    /**
     * 合同编号获取扣款金额
     * @param contractnum
     * @return
     */
    @Override
    public BigDecimal getDeductionlist(String contractnum) {
        List<TfFinanceDeduction> deductionlist = financeMapper.getDeductionByContract(contractnum);
        if(deductionlist == null || deductionlist.size() == 0){
            return BigDecimal.ZERO;
        }
        BigDecimal decimal = BigDecimal.ZERO;
        for (TfFinanceDeduction d : deductionlist) {
            decimal = BigDecimalUtil.safeAdd(decimal,d.getTffdAmount());
        }
        return decimal;
    }

    @Override
    public BigDecimal getPaidByApplyNum(String applynum) {
        //获取所有的借款单
        List<TfLoan> loanlist = financeMapper.getLoanByApplyNum(applynum);
        BigDecimal ldecimal = BigDecimal.ZERO;
        for (TfLoan loan:loanlist) {
            ldecimal = BigDecimalUtil.safeAdd(ldecimal,loan.getTflAmount());
        }
        //获取所有的报销单
        List<TfReimbursement> Rlist = financeMapper.getRByApplyNum(applynum);
        BigDecimal rdecimal = BigDecimal.ZERO;
        for (TfReimbursement r:Rlist) {
            rdecimal = BigDecimalUtil.safeAdd(rdecimal,r.getTfrAmount());
        }
        //获取所有的核账单
        List<TfNuclearAccounts> Alist = financeMapper.getAByApplyNum(applynum);
        BigDecimal adecimal = BigDecimal.ZERO;
        for (TfNuclearAccounts a :Alist) {
            adecimal = BigDecimalUtil.safeAdd(adecimal,a.getTfnaAuditedamount());
        }
        return BigDecimalUtil.safeAdd(BigDecimalUtil.safeSubtract(false,ldecimal,adecimal),rdecimal);
    }

    /**
     * 获取结算金额
     * @param contractnum
     * @param applynm
     * @return
     */
    @Override
    public BigDecimal getStatement(String contractnum, String applynm) {
        List<TfFinanceSettlement> list = null;
        if(StringUtil.isNotEmpty(contractnum)){
            list = financeMapper.getStatement(contractnum);
        }else{
            list = financeMapper.getStatementByApplyNum(applynm);
        }
        BigDecimal result = BigDecimal.ZERO;
        for (TfFinanceSettlement sett : list) {
            result = BigDecimalUtil.safeAdd(result,sett.getTffsSamount());
        }
        return result;
    }

    @Override
    public BigDecimal getLoanAmountByCostAndContractNum(String contractnum, String tfcoName) {
        List<TfCostobject> list = financeMapper.getLoanAmountByCostAndContractNum(contractnum,tfcoName);
        BigDecimal decimal = BigDecimal.ZERO;
        for (TfCostobject cost: list) {
            decimal = BigDecimalUtil.safeAdd(decimal,cost.getTfcoMpval());
        }
        return decimal;
    }

    @Override
    public BigDecimal getRAmountByCostAndContractNum(String contractnum, String tfcoName) {
        List<TfCostobject> list = financeMapper.getRAmountByCostAndContractNum(contractnum,tfcoName);
        BigDecimal decimal = BigDecimal.ZERO;
        for (TfCostobject cost: list) {
            decimal = BigDecimalUtil.safeAdd(decimal,cost.getTfcoMpval());
        }
        return decimal;
    }

    @Override
    public List<TfCostobject> queryCostByCostAndContractNum(String contractnum, String costObj) {
        return financeMapper.queryCostByCostAndContractNum(contractnum,costObj);
    }

    @Override
    public List<Map<String, Object>> getContractCost(String id) {
        return financeMapper.getContractCost(id);
    }

    @Override
    public TfCostobject setBookCost(TfCostobject cost, List<TfCostobject> costobj, TfContract contract, String infotypeid, BigDecimal decimal, String infotype) {
        TfCostobject costboot = new TfCostobject();
        BeanUtils.copyProperties(cost, costboot);
        //合同编号
        costboot.setTfcoContractnum(contract.getTfcProjectnum());
        //合同含税金额,单项成本对象的金额
        Map<String, BigDecimal> map = splitCostToMap(costobj);
        costboot.setTfcoContracttax(map.get(costboot.getTfcoName()));
        //单项产值
         BigDecimal oval = getReportCostAmount(contract.getTfcProjectnum(), costboot.getTfcoName());
         //已付,单项成本对象的已付
         costboot.setTfcoAmountpaid(decimal);
        //产值
         costboot.setTfcoCumulativeval(oval);
         costboot.setId(UUID.randomUUID().toString().replaceAll("_",""));
         //待付款业务id
         costboot.setTfcoUpayment(infotypeid);
         costboot.setTfcoInfotype(infotype);
         return costboot;
    }
    private Map<String, BigDecimal> splitCostToMap(List<TfCostobject> costobj) {
        Map<String, BigDecimal> map = new HashMap<>();
        for (TfCostobject cost: costobj) {
            String costname = cost.getTfcoName();
            BigDecimal decimal = cost.getTfcoAmount();
            map.put(costname,decimal);
        }
        return map;
    }
    //出纳点完给时间
    @Override
    public void PendingUpdateCostByInfotypeId(String infotypeid) {
        financeMapper.PendingUpdateCostByInfotypeId(new Date(), infotypeid);
    }

    //单项已付
    @Override
    public BigDecimal getPaidByContractNumAndCostObj(String contractnum, String tfcoName) {
        BigDecimal Ldeciaml = getLoanAmountByCostAndContractNum(contractnum,tfcoName);
        BigDecimal Rdecimal = getRAmountByCostAndContractNum(contractnum,tfcoName);
        //获取所有的核账单的子表
        BigDecimal decimal = BigDecimal.ZERO;
        List<TfCostobject> list = financeMapper.getCostListUseNuclearAccounts(contractnum,tfcoName);
        for (TfCostobject cost : list) {
            decimal = BigDecimalUtil.safeAdd(decimal, cost.getTfcoAudited());
        }
        return BigDecimalUtil.safeAdd(Ldeciaml,Rdecimal).subtract(decimal);
    }

    @Override
    public Map queryEntity(String tab, String id) {
        return financeMapper.queryEntity(tab,id);
    }

    @Override
    public List<TfReimbursement> getRByContractNum(String contractnum) {
        return financeMapper.getRByContractNum(contractnum);
    }

    @Override
    public String queryattachement(String acepptanceshet) {
        return financeMapper.queryattachement(acepptanceshet);
    }

    @Override
    public List<TfReimbursementPage> getReimbursementPage(int year) {
        return financeMapper.getReimbursementPage(year);
    }

    @Override
    public List<TfLoanPage> getloanPage(Integer year) {
        return financeMapper.getloanPage(year);
    }

    @Override
    public List<TfNuclearAccountsPage> getclearPage(Integer year) {
        return financeMapper.getclearPage(year);
    }

    private BigDecimal getReportCostAmount(String contractnum, String tfcoName) {
        List<TfCostobject>  costlist = queryCostByCostAndContractNum(contractnum,tfcoName);
        BigDecimal decimal = BigDecimal.ZERO;
        for (TfCostobject  cost : costlist) {
            decimal = BigDecimalUtil.safeAdd(decimal,cost.getTfcoMpval());
        }
        return decimal;
    }

    /**
     * 合同扣减金额
     * @param contractnum
     * @return
     */
    @Override
    public BigDecimal getContractLess(String contractnum) {
        BigDecimal decimal = BigDecimal.ZERO;
        List<TfFinanceContractless> list = financeMapper.getContractLess(contractnum);
        for ( TfFinanceContractless less: list) {
            decimal = BigDecimalUtil.safeAdd(decimal, less.getTffcAmount());
        }
        return decimal;
    }
}
