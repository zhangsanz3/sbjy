package org.jeecg.modules.finance.controller;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.extern.log4j.Log4j;
import net.sf.json.JSONObject;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.service.ISysDepartService;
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
import org.jeecg.modules.finance.vo.TfLoanPage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 借款
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Api(tags="借款")
@RestController
@RequestMapping("/finance/tfLoan")
@Slf4j
public class TfLoanController {
	@Autowired
	private ITfLoanService tfLoanService;
	@Autowired
	private ITfCostobjectService tfCostobjectService;
	@Autowired
	private ISysDepartService sysDepartService;
	@Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private ITfFinancePendingService tfFinancePendingService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private ITfFinalaccountsService tfFinalaccountsService;
	/**
	 * 分页列表查询
	 *
	 * @param tfLoan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "借款-分页列表查询")
	@ApiOperation(value="借款-分页列表查询", notes="借款-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfLoanList")
	public Result<?> queryPageList(TfLoan tfLoan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfLoan> queryWrapper = QueryGenerator.initQueryWrapper(tfLoan, req.getParameterMap());
		Page<TfLoan> page = new Page<TfLoan>(pageNo, pageSize);
		queryWrapper.orderByDesc("tfl_company","create_time");
		IPage<TfLoan> pageList = tfLoanService.page(page, queryWrapper);
		return Result.ok(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tfLoanPage
	 * @return
	 */
	@AutoLog(value = "借款-添加")
	@ApiOperation(value="借款-添加", notes="借款-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfLoanPage tfLoanPage) {
		tfLoanPage.setTflApplynum(tfLoanPage.getTflApplynum());
		tfLoanPage.setTflContractnum(tfLoanPage.getTflContractnum());
		tfLoanPage.setCurrentYear(LocalDate.now().getYear()+"");
		TfLoan tfLoan = new TfLoan();
		BeanUtils.copyProperties(tfLoanPage, tfLoan);
		String num = financeService.getNumX("JK",tfLoanPage.getTflCompany(), tfLoanPage.getTflPname(),StringUtil.getMoreOne(lastNum(tfLoanPage.getTflCompany())));
		tfLoan.setTflNum(num);
		tfLoan.setFlowkey(getflowkey(tfLoan));
		tfLoanService.saveMain(tfLoan, tfLoanPage.getTfCostobjectList());
		if(Constants.IS_TEST){test(tfLoan);}
		return Result.ok("添加成功！");
	}

	 private void test(TfLoan tfLoan) {
		tfLoan.setFlowstatus("2");
		tfLoanService.updateById(tfLoan);
		updatestatus(tfLoan);
	}

	 private String getflowkey(TfLoan tfLoan) {
		return financeService.getFlowKey(tfLoan.getTflCompany() ,getapplycode(tfLoan), Constants.REIMBURSEMENT, getPlanType(tfLoan));
	 }

	 private boolean getPlanType(TfLoan tfLoan){
		return financeService.isoutplan(getLoanPlan(tfLoan));
	 }
	 /**
	  * 获取计划 请示/合同的
	  * @param tfLoan
	  * @return
	  */
	 private String getLoanPlan(TfLoan tfLoan){
		 String applynum = tfLoan.getTflApplynum();
		 String contractnum = tfLoan.getTflContractnum();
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
	  * @param tfLoan
	  * @return
	  */
	 private String getapplycode(TfLoan tfLoan){
		 String applynum = tfLoan.getTflApplynum();
		 String contractnum = tfLoan.getTflContractnum();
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
			 return financeService.getNoApplyContractCode(contract.getTfcProjectnum());
		 }
		 return null;
	 }


	 private String lastNum(String companyId) {
		 Map m = tfLoanService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company) {
		 QueryWrapper<TfLoan> wapper = new QueryWrapper<>();
		 wapper.eq("tfl_company", company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 wapper.select("max(RIGHT(tfl_num, 6)) as num");
//		 wapper.select("max(tfl_num) as num");
		 return wapper;
	 }

	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfLoan lf) {
		 tfLoanService.updateById(lf);
		 lf = tfLoanService.getById(lf.getId());
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_CALLBACK) || lf.getFlowstatus().equals(Constants.FLOWABLE_REFUSE)){
			 //添加到流水
			 financeService.addFlowing(lf.getTflAmount().negate(),lf.getBsncode(), lf.getId(), lf.getTflCompany(),lf.getTflApplynum(),lf.getTflContractnum(), lf.getCreateBy());
		 }
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 addMsg(lf);
		 }
		 try{
			 List<TfCostobject>  costlist = tfCostobjectService.selectByMainId(lf.getId());
			 for (TfCostobject cost : costlist) {
				 tfFinalaccountsService.updateAmount(lf.getTflCompany(),lf.getTflPname(),cost.getTfcoBudget(),Integer.parseInt(lf.getCurrentYear()),lf.getCreateTime(),cost.getTfcoAmount(),true);
			 }
		 }catch (Exception e){
			 log.info(Arrays.toString(e.getStackTrace()));
		 }
		 return Result.ok("成功!");
	 }

	/**
	 *  编辑
	 *
	 * @param tfLoanPage
	 * @return
	 */
	@AutoLog(value = "借款-编辑")
	@ApiOperation(value="借款-编辑", notes="借款-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfLoanPage tfLoanPage) {
		tfLoanPage.setTflApplynum(tfLoanPage.getTflApplynum());
		tfLoanPage.setTflContractnum(tfLoanPage.getTflContractnum());
		TfLoan tfLoan = new TfLoan();
		BeanUtils.copyProperties(tfLoanPage, tfLoan);
		TfLoan tfLoanEntity = tfLoanService.getById(tfLoan.getId());
		if(tfLoanEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfLoan.setFlowkey(getflowkey(tfLoan));
		tfLoanService.updateMain(tfLoan, tfLoanPage.getTfCostobjectList());
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "借款-通过id删除")
	@ApiOperation(value="借款-通过id删除", notes="借款-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfLoanService.delMain(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "借款-批量删除")
	@ApiOperation(value="借款-批量删除", notes="借款-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfLoanService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "借款-通过id查询")
	@ApiOperation(value="借款-通过id查询", notes="借款-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfLoan tfLoan = tfLoanService.getById(id);
		if(tfLoan==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfLoan);
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "成本对象通过主表ID查询")
	@ApiOperation(value="成本对象主表ID查询", notes="成本对象-通主表ID查询")
	@GetMapping(value = "/queryTfCostobjectByMainId")
	public Result<?> queryTfCostobjectListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(id);
		return Result.ok(tfCostobjectList);
	}




	 /**
    * 导出excel
    *
    * @param request
    * @param tfLoan
    */
	@RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfLoanList")
    public ModelAndView exportXls(HttpServletRequest request, TfLoan tfLoan) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfLoan> queryWrapper = QueryGenerator.initQueryWrapper(tfLoan, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfLoan> queryList = tfLoanService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfLoan> tfLoanList = new ArrayList<TfLoan>();
      if(oConvertUtils.isEmpty(selections)) {
          tfLoanList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfLoanList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfLoanPage> pageList = new ArrayList<TfLoanPage>();
      for (TfLoan main : tfLoanList) {
          TfLoanPage vo = new TfLoanPage();
          BeanUtils.copyProperties(main, vo);
          List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
          vo.setTfCostobjectList(tfCostobjectList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "借款列表");
      mv.addObject(NormalExcelConstants.CLASS, TfLoanPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("借款数据", "导出人:"+sysUser.getRealname(), "借款"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
    }
	 /**
	  * 依据借款编号获取请示信息
	  */
	 @AutoLog(value = "通过借款编号查询信息")
	 @ApiOperation(value="通过借款编号查询信息", notes="通过借款编号查询信息")
	 @GetMapping(value = "/queryByLoanNum")
	 public Result<?> queryByLoanNum(@RequestParam(name="loannum",required=true) String loannum) {
		 QueryWrapper<TfLoan> wrapper = new QueryWrapper<TfLoan>();
		 wrapper.eq("tfl_num",loannum);
		 TfLoan loan = tfLoanService.getOne(wrapper);
		 if(loan==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.ok(loan);
	 }

	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfLoan loan = tfLoanService.getById(id);
		 String gbmfzr = financeService.getgbmfzr(null);
//		 if(StringUtil.isEmpty(gbmfzr)){
//			 gbmfzr = "";
//		 }
		 map.put("budget", loan.getTflType());
		 map.put("gbmfzr", gbmfzr);
		 map.put("headline", loan.getTflTitle());
		 map.put("urgent",loan.getUrgent());
		 map.put("projectname",loan.getTflPname());//项目名称
		 map.put("company",loan.getTflCompany());//公司名称
		 map.put("money",loan.getTflAmount());//借款金额
		 if(StringUtil.isNotEmpty(loan.getTflContractnum())){
			 map.put("hascontract", Constants.Y);
		 }else{
			 map.put("hascontract", Constants.N);
		 }
		 return map;
	 }

	 public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		 String flowid = (String) data.get("flowid");
		 String status = (String) data.get("status");
		 TfLoan lf = tfLoanService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfLoanService.saveOrUpdate(lf);
		 //添加到流水
		 financeService.addFlowing(lf.getTflAmount().negate(),lf.getBsncode(), lf.getId(), lf.getTflCompany(),lf.getTflApplynum(),lf.getTflContractnum(), financeService.getLoginUser().getUsername());
	 }

	 /**
	  * 审批完成
	  * @param id
	  */
//	 public void getApplyMapOver(String id) {
//		 TfLoan lf = tfLoanService.getById(id);
//		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_CALLBACK) || lf.getFlowstatus().equals(Constants.FLOWABLE_REFUSE)){
//			 //添加到流水
//			 financeService.addFlowing(lf.getTflAmount(),lf.getBsncode(), lf.getId(), lf.getTflCompany(), lf.getCreateBy());
//		 }
//		 String url = "/finance/tfLoan/queryById?id="+id;//单据信息
//	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfLoan lf = tfLoanService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfLoanService.saveOrUpdate(lf);
		 System.out.println("===================leaveflow====callback======================");
		 return Result.ok();
	 }


	 /**
	  * 添加到出纳表
	  */
	 private void addMsg(TfLoan loan) {
		 if (loan == null) {
			 loan = tfLoanService.getById(loan.getId());
		 }
		 //出纳
		 financeService.addCashierTodo(loan.getTflAmount(), loan.getBsncode(), loan.getTflCompany(), loan.getTflTitle(), loan.getTflNum(),loan.getId());
		 //提醒
		 financeService.tipmsg(loan.getId(),loan.getTflNum(),loan.getTflTitle(),loan.getCreateBy(),loan.getBsncode(),null);
	 	//添加合同台账
		addbook(loan);
	 }

	 private void addbook(TfLoan loan) {
		 try{
			 QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
			 wrapper.eq("tfsb_cnum",loan.getTflContractnum());
			 TfStandingBook book = tfStandingBookService.getOne(wrapper);
			 //已付金额 = 合同台账金额 + 借款金额;
			 BigDecimal alreadyamount = BigDecimalUtil.safeAdd(BigDecimal.ZERO,book.getTfsbAmountpaid(),loan.getTflAmount());
			 TfContract contract = financeService.getContractByNum(loan.getTflContractnum());
			 /**
			  *  未付 = 结算 - 已付
			  *  未付 = 产值 - 已付
			  *  未付 = 合同金额 - 已付
			  */
			 //未付金额
			 BigDecimal unamount = BigDecimal.ZERO;
			 //取结算单
			 BigDecimal statementsure = financeService.getStatement(loan.getTflContractnum(),null);
			 if(statementsure.compareTo(BigDecimal.ZERO) > 0){
				 //结算 - 已付
				 unamount =  BigDecimalUtil.safeSubtract(false,statementsure,alreadyamount);
			 }else{
				 //获取产值
				 BigDecimal repval = financeService.getcostobj(loan.getTflContractnum());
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
			 /**
			  *  添加台账细项目
			  */
			 //合同编号
			 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(loan.getId());
			 List<TfCostobject> contractObjList = tfCostobjectService.selectByMainId(contract.getId());
			 for (TfCostobject cost : costobjectList) {
				 TfCostobject costboot = financeService.setBookCost(cost,contractObjList,contract,loan.getId(), cost.getTfcoAmount(), Constants.LOAN);
				 costboot.setTfcoInfotypeid(book.getId());
				 tfCostobjectService.save(costboot);
			 }
		 }catch (Exception e){
			 log.info(e.getMessage());
		 	log.info(Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]","").replaceAll(",","\n"));
		 }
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
              List<TfLoanPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfLoanPage.class, params);
              for (TfLoanPage page : list) {
                  TfLoan po = new TfLoan();
                  BeanUtils.copyProperties(page, po);
                  tfLoanService.saveMain(po, page.getTfCostobjectList());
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

	 private String createNum(String companyId ,String bsncode){
		 SysDepart depart = sysDepartService.getById(companyId);

		 return depart.getShortname() + "-" + "-QS-" + DateUtils.getYear() + "-" + getNum();
	 }
	 private String getNum(){
		 int count = tfLoanService.count();
		 String str = "0000";
		 return str.substring(0,str.length()- (count + "").length()) + (count + 1);
	 }

}
