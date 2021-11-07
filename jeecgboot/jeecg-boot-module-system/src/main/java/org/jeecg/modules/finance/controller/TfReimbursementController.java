package org.jeecg.modules.finance.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.util.BigDecimalUtil;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.vo.TfReimbursementPage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 报销
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Api(tags="报销")
@RestController
@RequestMapping("/finance/tfReimbursement")
@Slf4j
public class TfReimbursementController {
	@Autowired
	private ITfReimbursementService tfReimbursementService;
	@Autowired
	private ITfTravelTrafficService tfTravelTrafficService;
	@Autowired
	private ITfTravelStayService tfTravelStayService;
	@Autowired
	private ITfTravelTripService tfTravelTripService;
	@Autowired
	private ITfTravelCityfeeService tfTravelCityfeeService;
	@Autowired
	private ITfTravelAllowanceService tfTravelAllowanceService;
	@Autowired
	private ITfTravelOtherService tfTravelOtherService;
	@Autowired
	private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private ITfFinancePendingService tfFinancePendingService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfContractService tfContractService;
	 @Autowired
	 private ITfApplyService tfApplyService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private ITfLoanService tfLoanService;
	 @Autowired
	 private ITfFinalaccountsService tfFinalaccountsService;
	/**
	 * 分页列表查询
	 *
	 * @param tfReimbursement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "报销-分页列表查询")
	@ApiOperation(value="报销-分页列表查询", notes="报销-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfReimbursementList")
	public Result<?> queryPageList(TfReimbursement tfReimbursement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfReimbursement> queryWrapper = QueryGenerator.initQueryWrapper(tfReimbursement, req.getParameterMap());
		
		Page<TfReimbursement> page = new Page<TfReimbursement>(pageNo, pageSize);
		queryWrapper.orderByDesc("company","create_time");
		IPage<TfReimbursement> pageList = tfReimbursementService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfReimbursementPage
	 * @return
	 */
	@AutoLog(value = "报销-添加")
	@ApiOperation(value="报销-添加", notes="报销-添加")
	@PostMapping(value = "/add")
	@PermissionData(pageComponent = "finance/TfApplyList")
	public Result<?> add(@RequestBody TfReimbursementPage tfReimbursementPage) {
		tfReimbursementPage.setCurrentYear(LocalDate.now().getYear()+"");
		TfReimbursement tfReimbursement = new TfReimbursement();
		BeanUtils.copyProperties(tfReimbursementPage, tfReimbursement);
		String num = financeService.getNumX("BX",tfReimbursementPage.getCompany(), tfReimbursementPage.getProjectname(),StringUtil.getMoreOne(lastNum(tfReimbursementPage.getCompany())));
		tfReimbursement.setTfrNum(num);
		tfReimbursement.setFlowkey(getFlowKey(tfReimbursement));
		tfReimbursementService.saveMain(tfReimbursement, tfReimbursementPage.getTfTravelTrafficList(),tfReimbursementPage.getTfTravelStayList(),tfReimbursementPage.getTfTravelTripList(),tfReimbursementPage.getTfTravelCityfeeList(),tfReimbursementPage.getTfTravelAllowanceList(),tfReimbursementPage.getTfTravelOtherList(),tfReimbursementPage.getTfCostobjectList());
		if(Constants.IS_TEST){test(tfReimbursement);}
		return Result.ok("添加成功！");
	}

	 private void test(TfReimbursement tf) {
		tf.setFlowstatus("2");
		tfReimbursementService.updateById(tf);
		updatestatus(tf);
	 }

	 private String lastNum(String companyId) {
		 Map m = tfReimbursementService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company) {
		 QueryWrapper<TfReimbursement> wapper = new QueryWrapper<>();
		 wapper.eq("company", company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 wapper.select("max(RIGHT(tfr_num, 6)) as num");
		 return wapper;
	 }


	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfReimbursement lf) {
		 tfReimbursementService.updateById(lf);
		 lf = tfReimbursementService.getById(lf.getId());
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_CALLBACK) || lf.getFlowstatus().equals(Constants.FLOWABLE_REFUSE)){
			 //添加流水
			 financeService.addFlowing(lf.getTfrAmount(),lf.getBsncode(),lf.getId(),lf.getCompany(),lf.getTfrApplynum(),lf.getTfrContractno(), lf.getCreateBy());
		 }
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 addMsg(lf);
		 }
		 try{
			 List<TfCostobject>  costlist = tfCostobjectService.selectByMainId(lf.getId());
			 for (TfCostobject cost : costlist) {
				 tfFinalaccountsService.updateAmount(lf.getCompany(),lf.getProjectname(),cost.getTfcoBudget(),Integer.parseInt(lf.getCurrentYear()),lf.getCreateTime(),cost.getTfcoAmount(),true);
			 }
		 }catch (Exception e){
		 	log.info(Arrays.toString(e.getStackTrace()));
		 }
		 return Result.ok("成功!");
	 }

	/**
	 *  编辑
	 *
	 * @param tfReimbursementPage
	 * @return
	 */
	@AutoLog(value = "报销-编辑")
	@ApiOperation(value="报销-编辑", notes="报销-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfReimbursementPage tfReimbursementPage) {
		TfReimbursement tfReimbursement = new TfReimbursement();
		BeanUtils.copyProperties(tfReimbursementPage, tfReimbursement);
		TfReimbursement tfReimbursementEntity = tfReimbursementService.getById(tfReimbursement.getId());
		if(tfReimbursementEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfReimbursement.setFlowkey(getFlowKey(tfReimbursement));
		tfReimbursementService.updateMain(tfReimbursement, tfReimbursementPage.getTfTravelTrafficList(),tfReimbursementPage.getTfTravelStayList(),tfReimbursementPage.getTfTravelTripList(),tfReimbursementPage.getTfTravelCityfeeList(),tfReimbursementPage.getTfTravelAllowanceList(),tfReimbursementPage.getTfTravelOtherList(),tfReimbursementPage.getTfCostobjectList());
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "报销-通过id删除")
	@ApiOperation(value="报销-通过id删除", notes="报销-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfReimbursementService.delMain(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "报销-批量删除")
	@ApiOperation(value="报销-批量删除", notes="报销-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfReimbursementService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "报销-通过id查询")
	@ApiOperation(value="报销-通过id查询", notes="报销-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfReimbursement tfReimbursement = tfReimbursementService.getById(id);
		if(tfReimbursement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfReimbursement);

	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "交通费通过主表ID查询")
	@ApiOperation(value="交通费主表ID查询", notes="交通费-通主表ID查询")
	@GetMapping(value = "/queryTfTravelTrafficByMainId")
	public Result<?> queryTfTravelTrafficListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelTraffic> tfTravelTrafficList = tfTravelTrafficService.selectByMainId(id);
		return Result.ok(tfTravelTrafficList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "住宿通过主表ID查询")
	@ApiOperation(value="住宿主表ID查询", notes="住宿-通主表ID查询")
	@GetMapping(value = "/queryTfTravelStayByMainId")
	public Result<?> queryTfTravelStayListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelStay> tfTravelStayList = tfTravelStayService.selectByMainId(id);
		return Result.ok(tfTravelStayList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "差旅行程通过主表ID查询")
	@ApiOperation(value="差旅行程主表ID查询", notes="差旅行程-通主表ID查询")
	@GetMapping(value = "/queryTfTravelTripByMainId")
	public Result<?> queryTfTravelTripListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelTrip> tfTravelTripList = tfTravelTripService.selectByMainId(id);
		return Result.ok(tfTravelTripList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "市内交通费通过主表ID查询")
	@ApiOperation(value="市内交通费主表ID查询", notes="市内交通费-通主表ID查询")
	@GetMapping(value = "/queryTfTravelCityfeeByMainId")
	public Result<?> queryTfTravelCityfeeListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelCityfee> tfTravelCityfeeList = tfTravelCityfeeService.selectByMainId(id);
		return Result.ok(tfTravelCityfeeList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "出差补贴通过主表ID查询")
	@ApiOperation(value="出差补贴主表ID查询", notes="出差补贴-通主表ID查询")
	@GetMapping(value = "/queryTfTravelAllowanceByMainId")
	public Result<?> queryTfTravelAllowanceListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelAllowance> tfTravelAllowanceList = tfTravelAllowanceService.selectByMainId(id);
		return Result.ok(tfTravelAllowanceList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "差旅其他事项通过主表ID查询")
	@ApiOperation(value="差旅其他事项主表ID查询", notes="差旅其他事项-通主表ID查询")
	@GetMapping(value = "/queryTfTravelOtherByMainId")
	public Result<?> queryTfTravelOtherListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelOther> tfTravelOtherList = tfTravelOtherService.selectByMainId(id);
		return Result.ok(tfTravelOtherList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算科目通过主表ID查询")
	@ApiOperation(value="预算科目主表ID查询", notes="预算科目-通主表ID查询")
	@GetMapping(value = "/queryTfCostobjectByMainId")
	public Result<?> queryTfCostobjectListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(id);
		return Result.ok(tfCostobjectList);
	}

	 /**
	  * 获取已付金额
	  *co
	  * @param contractnum
	  * @return
	  */
	 @AutoLog(value = "合同编号查询已付金额")
	 @ApiOperation(value="合同编号查询已付金额", notes="合同编号查询已付金额")
	 @GetMapping(value = "/queryAlreadyAmount")
	 public Result<?> queryAlreadyAmount(@RequestParam(name="contractnum",required=true) String contractnum) {
//		 return Result.ok(financeService.getPaidByContractNum(contractnum));
		 QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
		 wrapper.eq("tfsb_cnum",contractnum);
		 TfStandingBook book = tfStandingBookService.getOne(wrapper);
		 return Result.ok(StringUtil.isNotEmpty(book.getTfsbAmountpaid()) ? book.getTfsbAmountpaid() : 0);
	 }

		 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfReimbursement lf = tfReimbursementService.getById(id);
		 String connum = lf.getTfrContractno();
		 map.put("hascontract", "0");
		 if(StringUtil.isNotEmpty(connum)) {
			 map.put("hascontract", "1");
		 }else {
			 TfApply apply = tfApplyService.getOne(new LambdaQueryWrapper<TfApply>().eq(TfApply::getTfaNum, lf.getTfrApplynum()));
			 map.put("hascontract",apply.getTfaHascontract());
		 }
		 
		// map.put("gbmfzr", financeService.getgbmfzr(null));//为什么？！
		 map.put("budget", lf.getTfrBudgettype());
		 map.put("headline", lf.getTfrTitle());
		 map.put("urgent",lf.getUrgent());
		 map.put("projectname",lf.getProjectname());//项目名称
		 map.put("company",lf.getCompany());//公司名称
		 map.put("money",lf.getTfrAmount());//金额
		 map.put("budget",lf.getTfrBudgettype());//预算内外0 内1 外
		 return map;
	 }

	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfReimbursement lf = tfReimbursementService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfReimbursementService.saveOrUpdate(lf);
		 System.out.println("===================leaveflow====callback======================");
		 return Result.ok();
	 }

	 /**
	  * 审批前
	  * @param req
	  * @param data
	  * @param id
	  * @param entity
	  */
	 public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		 String flowid = (String) data.get("flowid");
		 String status = (String) data.get("status");
		 TfReimbursement lf = tfReimbursementService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfReimbursementService.saveOrUpdate(lf);
		 //添加流水
		 financeService.addFlowing(lf.getTfrAmount().negate(),lf.getBsncode(),lf.getId(),lf.getCompany(),lf.getTfrApplynum(),lf.getTfrContractno(), financeService.getLoginUser().getUsername());
		 //进行预算校验
//		 checkAmount(lf);

	 }

	 /**
	  * 提交前进行预算校验
	  * @param lf
	  */
	 private boolean checkAmount(TfReimbursement lf){
	 	//得到申请单据或者合同单据的剩余金额
		 String applynum = lf.getTfrApplynum();
		 BigDecimal suramount = BigDecimal.ZERO;
		 BigDecimal initamount = BigDecimal.ZERO;//请示或者合同的初始金额
		 String code = "";
		 TfApply apply  = null;
		 if(StringUtil.isNotEmpty(applynum)){
			 suramount =  financeService.getSurAmountByApplyNum(applynum);
			 apply = financeService.getApplyByNum(applynum);
			 initamount = apply.getTfaApplytotal();
			 code = apply.getTfaApplytype();
		 }else{
			 suramount = financeService.getSurAmountByContractNum(lf.getTfrContractno());
			 TfContract contract = financeService.getContractByNum(lf.getTfrContractno());
			 initamount = contract.getTfcAmount();
			 //编码
			 code = financeService.getNoApplyContractCode(lf.getTfrContractno());
			 if(!StringUtil.isNotEmpty(code)){
			 	throw new RuntimeException("没有该合同所对应的审批流!");
			 }
		 }
		 //请示或者报销的剩余金额
		 BigDecimal surdecimal = BigDecimalUtil.safeAdd(initamount,suramount);
		 //报销金额
		 BigDecimal ramount = lf.getTfrAmount();
		 if(surdecimal.compareTo(ramount) < 0){//预算不满足,走预算外
		 	return false;
		 }else{
			return true;
		}
	 }
	 private String getFlowKey(TfReimbursement lf) {
		 if(StringUtil.isEmpty(lf.getTfrApplynum())){//半截合同
			 TfContract contract = financeService.getContractByNum(lf.getTfrContractno());
			 String code = financeService.getNoApplyContractCode(lf.getTfrContractno());
			 //集团审批
			 if(lf.getCompany().equals(Constants.JT_COMPANY_ID)){
				 return financeService.GroupFlowKey(code, Constants.REIMBURSEMENT);
			 }
			 //是否是计划外
			 if(financeService.isoutplan(lf.getTfrPlan())){
				 return financeService.OutPlanFlowKey(lf.getCompany(), Constants.REIMBURSEMENT, code);
			 }
			 //预算不满足走,计划外
			 BigDecimal initamount = contract.getTfcAmount();
			 BigDecimal spanamount = financeService.getSurAmountByContractNum(lf.getTfrContractno());//合同花费金额
			 BigDecimal surdecimal = BigDecimalUtil.safeAdd(initamount,spanamount);
			 if(surdecimal.compareTo(surdecimal) < 0) {//预算不满足,走预算外
			 	return financeService.OutPlanFlowKey(lf.getCompany(), Constants.REIMBURSEMENT, code);
			 }
			 //默认
			 String flowkey = financeService.companyShortName(lf.getCompany()) +  Constants.REIMBURSEMENT + code;
			 return flowkey.toLowerCase();
		 }else{
			 //集团审批
			 TfApply apply = financeService.getApplyByNum(lf.getTfrApplynum());
			 if(lf.getCompany().equals(Constants.JT_COMPANY_ID)){
				 return financeService.getGroupFlowKey(financeService.getApplyOneType(apply.getTfaApplytype()), Constants.REIMBURSEMENT);
			 }
			 //是否是计划外
			 if(financeService.isoutplan(lf.getTfrPlan())){
				 return financeService.OutPlanFlowKey(lf.getCompany(),  Constants.REIMBURSEMENT, financeService.getApplyOneType(apply.getTfaApplytype()));
			 }
			 //预算是否满足,不满足走计划外
			 BigDecimal spanamount =  financeService.getSurAmountByApplyNum(lf.getTfrApplynum());//请示花费金额
			 BigDecimal surdecimal = BigDecimalUtil.safeAdd(apply.getTfaApplytotal(),spanamount);
			 if(surdecimal.compareTo(surdecimal) < 0) {//预算不满足,走预算外
				 return financeService.OutPlanFlowKey(lf.getCompany(),  Constants.REIMBURSEMENT, financeService.getApplyOneType(apply.getTfaApplytype()));
			 }
			 String flowkey = financeService.companyShortName(lf.getCompany()) +  Constants.REIMBURSEMENT + financeService.getApplyOneType(apply.getTfaApplytype());
			 return flowkey.toLowerCase();
		 }
	 }


	 /**获取报销的计划
	  *
	  * @param lf
	  * @return
	  */
	 private String getRPlan(TfReimbursement lf){
	 	if(Constants.PLAN_OUT.equals(lf.getTfrPlan())){
	 		return Constants.PLAN_OUT;
		}
		 String applynum = lf.getTfrApplynum();
		 String contractnum = lf.getTfrContractno();
		 String plantype = Constants.PLAN_OUT;//计划外
		 TfApply apply = null;
		 TfContract contract = null;
		 if(StringUtil.isNotEmpty(applynum)){
			 apply = financeService.getApplyByNum(applynum);
		 }
		 if(StringUtil.isNotEmpty(contractnum)){
			 contract = financeService.getContractByNum(contractnum);
		 }
		 if(apply != null && contract != null
				 && StringUtil.isNotEmpty(apply.getTfaPlan()) && StringUtil.isNotEmpty(contract.getTfaPlan())){
			 if(apply.getTfaPlan().equals(contract.getTfaPlan())){
				 return apply.getTfaPlan();
			 }
		 }
		 if(apply != null){
			 return apply.getTfaPlan();
		 }
		 if(contract != null){
			 return contract.getTfaPlan();
		 }
		 return plantype;
	 }

	 /**
	  * 获取请示编码
	  * @param lf
	  * @return
	  */
	 private String getapplytype(TfReimbursement lf){
		 String applynum = lf.getTfrApplynum();
		 String contractnum = lf.getTfrContractno();
		 String type = null;
		 TfApply apply = null;
		 TfContract contract = null;
		 if(StringUtil.isNotEmpty(applynum)){
			 apply = financeService.getApplyByNum(applynum);
		 }
		 if(StringUtil.isNotEmpty(contractnum)){
			 contract = financeService.getContractByNum(contractnum);
		 }
		 if(apply != null){
			 return financeService.getApplyOneType(apply.getTfaApplytype());
		 }
		 if(contract != null){
			 return financeService.getNoApplyContractCode(contractnum);
		 }
		 return null;
	 }




//	 public void getApplyMapOver(String id) {
//		 TfReimbursement lf = tfReimbursementService.getById(id);
//		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_CALLBACK) || lf.getFlowstatus().equals(Constants.FLOWABLE_REFUSE)){
//			 //添加流水
//			 financeService.addFlowing(lf.getTfrAmount(),lf.getBsncode(),lf.getId(),lf.getCompany());
//		 }
//		 String url = "/finance/tfReimbursement/queryById?id="+id;//单据信息
//	 }

    /**
    * 导出excel
    *
    * @param request
    * @param tfReimbursement
    */
    @RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfReimbursementList")
    public ModelAndView exportXls(HttpServletRequest request, TfReimbursement tfReimbursement) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfReimbursement> queryWrapper = QueryGenerator.initQueryWrapper(tfReimbursement, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfReimbursement> queryList = tfReimbursementService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfReimbursement> tfReimbursementList = new ArrayList<TfReimbursement>();
      if(oConvertUtils.isEmpty(selections)) {
          tfReimbursementList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfReimbursementList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfReimbursementPage> pageList = new ArrayList<TfReimbursementPage>();
      for (TfReimbursement main : tfReimbursementList) {
          TfReimbursementPage vo = new TfReimbursementPage();
          BeanUtils.copyProperties(main, vo);
          List<TfTravelTraffic> tfTravelTrafficList = tfTravelTrafficService.selectByMainId(main.getId());
          vo.setTfTravelTrafficList(tfTravelTrafficList);
          List<TfTravelStay> tfTravelStayList = tfTravelStayService.selectByMainId(main.getId());
          vo.setTfTravelStayList(tfTravelStayList);
          List<TfTravelTrip> tfTravelTripList = tfTravelTripService.selectByMainId(main.getId());
          vo.setTfTravelTripList(tfTravelTripList);
          List<TfTravelCityfee> tfTravelCityfeeList = tfTravelCityfeeService.selectByMainId(main.getId());
          vo.setTfTravelCityfeeList(tfTravelCityfeeList);
          List<TfTravelAllowance> tfTravelAllowanceList = tfTravelAllowanceService.selectByMainId(main.getId());
          vo.setTfTravelAllowanceList(tfTravelAllowanceList);
          List<TfTravelOther> tfTravelOtherList = tfTravelOtherService.selectByMainId(main.getId());
          vo.setTfTravelOtherList(tfTravelOtherList);
          List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
          vo.setTfCostobjectList(tfCostobjectList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "报销列表");
      mv.addObject(NormalExcelConstants.CLASS, TfReimbursementPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("报销数据", "导出人:"+sysUser.getRealname(), "报销"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
    }

	 /**
	  * 添加到出纳表
	  */
	 private void addMsg(TfReimbursement lf ){
		 //出纳
		 financeService.addCashierTodo(lf.getTfrAmount(), lf.getBsncode(), lf.getCompany(), lf.getTfrTitle(), lf.getTfrNum(),lf.getId());
		 //提醒
		 financeService.tipmsg(lf.getId(),lf.getTfrNum(),lf.getTfrTitle(),lf.getCreateBy(),lf.getBsncode(),null);
	 	//合同台账
		 addAmountByBook(lf);
	 }

	 private void addAmountByBook(TfReimbursement lf) {
		 try{
			if(StringUtil.isEmpty(lf.getTfrContractno())) {
				return;
			}
			 QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
			 wrapper.eq("tfsb_cnum",lf.getTfrContractno());
			 TfStandingBook book = tfStandingBookService.getOne(wrapper);
//			 BigDecimal outval = financeService.getcostobj(lf.getTflContractnum());//产值(累计审核产值)
			 BigDecimal alreadyamount = BigDecimalUtil.safeAdd(BigDecimal.ZERO,book.getTfsbAmountpaid(),lf.getTfrAmount());//合同台账已付+ 报销金额;
//			 BigDecimal alreadyamount = financeService.getPaidByContractNum(lf.getTfrContractno());//已付(借款金额 - 核账 + 报销金额)
			 TfContract contract = financeService.getContractByNum(lf.getTfrContractno());
			 //未付金额
			 BigDecimal unamount = BigDecimal.ZERO;
			 //取结算单
			 BigDecimal statementsur = financeService.getStatement(lf.getTfrContractno(),null);
			 if(statementsur.compareTo(BigDecimal.ZERO) > 0){
				 //结算 - 已付
				 unamount =  BigDecimalUtil.safeSubtract(false,statementsur,alreadyamount);
			 }else{
				 //获取产值
				 BigDecimal repval = financeService.getcostobj(lf.getTfrContractno());
				 if(repval.compareTo(BigDecimal.ZERO) == 0){
					 //合同金额 - 已付金额
					 unamount = BigDecimalUtil.safeSubtract(false,contract.getTfcAmount(),alreadyamount);
				 }else{
					 //产值 - 已付
					 unamount =  BigDecimalUtil.safeSubtract(false,repval,alreadyamount);
				 }
			 }
			 book.setTfsbAmountpaid(alreadyamount);
			 book.setTfsbUamount(unamount);
			 tfStandingBookService.updateById(book);
			 //合同编号
			 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(lf.getId());
			 List<TfCostobject> contractObjList = tfCostobjectService.selectByMainId(contract.getId());
			 //获取
			 for (TfCostobject cost : costobjectList) {
				 TfCostobject costboot = financeService.setBookCost(cost,contractObjList,contract,lf.getId(), cost.getTfcoAmount(), Constants.REIMBURSEMENT);
				 costboot.setTfcoInfotypeid(book.getId());
				 tfCostobjectService.save(costboot);
			 }
		 }catch (Exception e){
		 	 log.info(e.getMessage());
			 log.info(Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]","").replaceAll(",","\n"));
		 }

	 }

	 @AutoLog(value = "获取在途金额,请示编号/合同编号")
	 @ApiOperation(value="获取在途金额,请示编号/合同编号", notes="获取在途金额,请示编号/合同编号")
	 @GetMapping(value = "/getOntheway")
	 public Result<?> getOntheway(@RequestParam(name="contractnum",required=false) String contractnum,
								  @RequestParam(name="applynum",required=false) String applynum) {
	 	BigDecimal result = BigDecimal.ZERO;
	 	if(StringUtil.isEmpty(applynum) && StringUtil.isEmpty(contractnum)){
			return Result.ok(result);
		}
	 	if(StringUtil.isNotEmpty(applynum)){
	 		//报销
			QueryWrapper<TfReimbursement> wapper = new QueryWrapper();
			wapper.eq("tfr_applynum", applynum);
			wapper.eq("flowstatus", Constants.FLOWABLE_RUNNING);
			List<TfReimbursement> list = tfReimbursementService.list(wapper);
			result = BigDecimalUtil.safeAdd(result, getAll(list));
			//借款
			QueryWrapper<TfLoan> lwapper = new QueryWrapper();
			lwapper.eq("tfl_applynum", applynum);
			lwapper.eq("flowstatus", Constants.FLOWABLE_RUNNING);
			List<TfLoan> llist = tfLoanService.list(lwapper);
			result = BigDecimalUtil.safeAdd(result, getAllBill(llist));

			return Result.ok(result);
		}
	 	if(StringUtil.isNotEmpty(contractnum)){
			//报销
			QueryWrapper<TfReimbursement> wapper = new QueryWrapper();
			wapper.eq("tfr_contractno", contractnum);
			wapper.eq("flowstatus", Constants.FLOWABLE_RUNNING);
			List<TfReimbursement> list = tfReimbursementService.list(wapper);
			result = BigDecimalUtil.safeAdd(result, getAll(list));
			//借款
			QueryWrapper<TfLoan> lwapper = new QueryWrapper();
			lwapper.eq("tfl_contractnum", contractnum);
			lwapper.eq("flowstatus", Constants.FLOWABLE_RUNNING);
			List<TfLoan> llist = tfLoanService.list(lwapper);
			result = BigDecimalUtil.safeAdd(result, getAllBill(llist));
		 	return Result.ok(result);
		}

		return Result.ok(result);
	 }

	 private BigDecimal getAllBill(List<TfLoan> llist) {
		BigDecimal result = BigDecimal.ZERO;
	 	for (TfLoan l: llist ) {
			result = BigDecimalUtil.safeAdd(result, l.getTflAmount());
		}
		return result;
	 }

	 private BigDecimal getAll(List<TfReimbursement> list) {
		 BigDecimal result = BigDecimal.ZERO;
		 for (TfReimbursement r : list) {
			 result = BigDecimalUtil.safeAdd(result, r.getTfrAmount());
		 }
	 	return result;
	 }


	 /**
    * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
      MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
      Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
      for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
          MultipartFile file = entity.getValue();// 获取上传文件对象
          ImportParams params = new ImportParams();
          params.setTitleRows(2);
          params.setHeadRows(1);
          params.setNeedSave(true);
          try {
              List<TfReimbursementPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfReimbursementPage.class, params);
              for (TfReimbursementPage page : list) {
                  TfReimbursement po = new TfReimbursement();
                  BeanUtils.copyProperties(page, po);
                  tfReimbursementService.saveMain(po, page.getTfTravelTrafficList(),page.getTfTravelStayList(),page.getTfTravelTripList(),page.getTfTravelCityfeeList(),page.getTfTravelAllowanceList(),page.getTfTravelOtherList(),page.getTfCostobjectList());
              }
              return Result.ok("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("文件导入失败:"+e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.ok("文件导入失败！");
    }

}
