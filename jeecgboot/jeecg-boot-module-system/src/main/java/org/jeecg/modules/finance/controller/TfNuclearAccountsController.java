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

import net.sf.json.JSONObject;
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
import org.jeecg.modules.finance.vo.TfNuclearAccountsPage;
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
 * @Description: 核账单
 * @Author: jeecg-boot
 * @Date:   2020-06-13
 * @Version: V1.0
 */
@Api(tags="核账单")
@RestController
@RequestMapping("/finance/tfNuclearAccounts")
@Slf4j
public class TfNuclearAccountsController {
	@Autowired
	private ITfNuclearAccountsService tfNuclearAccountsService;
	@Autowired
	private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfLoanService tfLoanService;
	 @Autowired
	 private ITfFinalaccountsService tfFinalaccountsService;
	/**
	 * 分页列表查询
	 *
	 * @param tfNuclearAccounts
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "核账单-分页列表查询")
	@ApiOperation(value="核账单-分页列表查询", notes="核账单-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfNuclearAccountsList")
	public Result<?> queryPageList(TfNuclearAccounts tfNuclearAccounts,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfNuclearAccounts> queryWrapper = QueryGenerator.initQueryWrapper(tfNuclearAccounts, req.getParameterMap());
		
		Page<TfNuclearAccounts> page = new Page<TfNuclearAccounts>(pageNo, pageSize);
		queryWrapper.orderByDesc("tfna_company","create_time");
		IPage<TfNuclearAccounts> pageList = tfNuclearAccountsService.page(page, queryWrapper);
		return Result.ok(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tfNuclearAccountsPage
	 * @return
	 */
	@AutoLog(value = "核账单-添加")
	@ApiOperation(value="核账单-添加", notes="核账单-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfNuclearAccountsPage tfNuclearAccountsPage) {
		tfNuclearAccountsPage.setCurrentYear(LocalDate.now().getYear()+"");
		TfNuclearAccounts tfNuclearAccounts = new TfNuclearAccounts();
		BeanUtils.copyProperties(tfNuclearAccountsPage, tfNuclearAccounts);
		String num = financeService.getNumX("HZ",tfNuclearAccountsPage.getTfnaCompany(), tfNuclearAccountsPage.getTfnaPname(), StringUtil.getMoreOne(lastNum(tfNuclearAccountsPage.getTfnaCompany())));
		tfNuclearAccounts.setTfnaNum(num);
		tfNuclearAccounts.setFlowkey(getFlowKey(tfNuclearAccounts));
		tfNuclearAccounts.setCodekey(getcodekey(tfNuclearAccounts));
		tfNuclearAccountsService.saveMain(tfNuclearAccounts, tfNuclearAccountsPage.getTfCostobjectList());
		if(Constants.IS_TEST){test(tfNuclearAccounts);}
		return Result.ok("添加成功！");
	}

	 private void test(TfNuclearAccounts lf) {
		lf.setFlowstatus("2");
		 tfNuclearAccountsService.updateById(lf);
		updatestatus(lf);
	 }

	 /**
	  * 获取编码
	  * @param tfNuclearAccounts
	  * @return
	  *
	  */
	 private String getcodekey(TfNuclearAccounts tfNuclearAccounts) {
		//取借款的flowkey
		 try{
			 String loannum = tfNuclearAccounts.getTfnaLoannum();
			 QueryWrapper<TfLoan> wrapper = new QueryWrapper<TfLoan>();
			 wrapper.eq("tfl_num",loannum);
			 TfLoan loan = tfLoanService.getOne(wrapper);
			 return loan.getFlowkey();
		 }catch (Exception e){

		 }
		return null;
	 }

	 private String lastNum(String companyId) {
		 Map m = tfNuclearAccountsService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company) {
		 QueryWrapper<TfNuclearAccounts> wapper = new QueryWrapper<>();
		 wapper.eq("tfna_company", company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 wapper.select("max(RIGHT(tfna_num, 6)) as num");
//		 wapper.select("max(tfna_num) as num");
		 return wapper;
	 }

	 private String getFlowKey(TfNuclearAccounts lf) {
	 	if(StringUtil.isEmpty(lf.getTfnaContractno())){
			QueryWrapper<TfLoan> wrapper = new QueryWrapper<TfLoan>();
			wrapper.eq("tfl_num",lf.getTfnaLoannum());
			TfLoan loan = tfLoanService.getOne(wrapper);
			TfApply tfApply = financeService.getApplyByNum(loan.getTflApplynum());
			return financeService.getFlowKey(lf.getTfnaCompany(), financeService.getApplyOneType(tfApply.getTfaApplytype()), Constants.ACCOUNTS, financeService.isoutplan(tfApply.getTfaPlan()));
		}
		String code = financeService.getNoApplyContractCode(lf.getTfnaContractno());
		String flowkey = financeService.companyShortName(lf.getTfnaCompany())+ Constants.ACCOUNTS +code;
		return flowkey.toLowerCase();
	 }

	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfNuclearAccounts lf) {
		 tfNuclearAccountsService.updateById(lf);
		 lf = tfNuclearAccountsService.getById(lf.getId());
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
		 	//出纳
			 financeService.addCashierTodo(lf.getTfnaAuditedamount(), lf.getBsncode(), lf.getTfnaCompany(), lf.getTfnaTitle(), lf.getTfnaNum(),lf.getId());
			 //提醒
			 financeService.tipmsg(lf.getId(),lf.getTfnaNum(),lf.getTfnaTitle(),lf.getCreateBy(),lf.getBsncode(),null);
			 addAmountByBook(lf);
		 }
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_REFUSE) || lf.getFlowstatus().equals(Constants.FLOWABLE_CALLBACK)){
			 String applynum = financeService.getApplyNumByContractNum(lf.getTfnaContractno());
		 	//添加到流水
			 financeService.addFlowing(lf.getTfnaAuditedamount().negate(),lf.getBsncode(), lf.getId(), lf.getTfnaCompany(),applynum,lf.getTfnaContractno(), lf.getCreateBy());
//			 addAmountByBook(lf);
		 }
		 try{
			 List<TfCostobject>  costlist = tfCostobjectService.selectByMainId(lf.getId());
			 for (TfCostobject cost : costlist) {
				 tfFinalaccountsService.updateAmount(lf.getTfnaCompany(),lf.getTfnaPname(),cost.getTfcoBudget(),Integer.parseInt(lf.getCurrentYear()),lf.getCreateTime(),cost.getTfcoAmount(),false);
			 }
		 }catch (Exception e){
			 log.info(Arrays.toString(e.getStackTrace()));
		 }
		 return Result.ok("成功!");
	 }
//	 private void addPadAmount(TfNuclearAccounts accounts){
//		 //已付金额=>核账金额
//		 TfStandingBook book = getStandingBook(accounts.getTfnaContractno());
////		 已付金额
//		 BigDecimal alreadyAmount  = financeService.getPaidByContractNum(accounts.getTfnaContractno());
//		 TfStandingBook tfStandingBook = book.setTfsbAmountpaid(alreadyAmount);
//		 //未付金额
//		 book.setTfsbUamount(BigDecimalUtil.safeSubtract(false,book.getTfsbCamount(),book.getTfsbAmountpaid()));
//		 tfStandingBookService.updacontractteById(book);
//	 }

	 private TfStandingBook getStandingBook(String contractnum){
		 QueryWrapper<TfStandingBook> wapper = new QueryWrapper();
		 wapper.eq("tfsb_cnum",contractnum);
		 TfStandingBook book = tfStandingBookService.getOne(wapper);
		 return book;
	 }
	/**
	 *  编辑
	 *
	 * @param tfNuclearAccountsPage
	 * @return
	 */
	@AutoLog(value = "核账单-编辑")
	@ApiOperation(value="核账单-编辑", notes="核账单-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfNuclearAccountsPage tfNuclearAccountsPage) {
		TfNuclearAccounts tfNuclearAccounts = new TfNuclearAccounts();
		BeanUtils.copyProperties(tfNuclearAccountsPage, tfNuclearAccounts);
		TfNuclearAccounts tfNuclearAccountsEntity = tfNuclearAccountsService.getById(tfNuclearAccounts.getId());
		if(tfNuclearAccountsEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfNuclearAccounts.setFlowkey(getFlowKey(tfNuclearAccounts));
		tfNuclearAccountsService.updateMain(tfNuclearAccounts, tfNuclearAccountsPage.getTfCostobjectList());
		return Result.ok("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "核账单-通过id删除")
	@ApiOperation(value="核账单-通过id删除", notes="核账单-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfNuclearAccountsService.delMain(id);
		return Result.ok("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "核账单-批量删除")
	@ApiOperation(value="核账单-批量删除", notes="核账单-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfNuclearAccountsService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "核账单-通过id查询")
	@ApiOperation(value="核账单-通过id查询", notes="核账单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfNuclearAccounts tfNuclearAccounts = tfNuclearAccountsService.getById(id);
		if(tfNuclearAccounts==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfNuclearAccounts);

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
	  * 依据借款编号获取请示信息
	  */
	 @AutoLog(value = "通过借款编号查询信息")
	 @ApiOperation(value="通过借款编号查询信息", notes="通过借款编号查询信息")
	 @GetMapping(value = "/queryByLoanNum")
	 public Result<?> queryByLoanNum(@RequestParam(name="loannum",required=true) String loannum) {
	 	if(hasloaninaccount(loannum)){
			return Result.error("该单据已经在核账!");
		}
		 QueryWrapper<TfLoan> wrapper = new QueryWrapper<TfLoan>();
		 wrapper.eq("tfl_num",loannum);
		 TfLoan loan = tfLoanService.getOne(wrapper);
		 if(loan==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.ok(loan);
	 }

	 /**
	  * 一个借款对一个核账单
	  * @param loannum
	  * @return
	  */
	 private boolean hasloaninaccount(String loannum) {
		 QueryWrapper<TfNuclearAccounts> wrapper = new QueryWrapper<TfNuclearAccounts>();
		 wrapper.eq("tfna_loannum",loannum);
		 if(tfNuclearAccountsService.count(wrapper) > 0){
		 	return true;
		 }
		 return false;
	 }

	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfNuclearAccounts accounts = tfNuclearAccountsService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", accounts.getTfnaTitle());
		 map.put("urgent",accounts.getUrgent());
		 map.put("projectname",accounts.getTfnaPname());//项目名称
		 map.put("company",accounts.getTfnaCompany());//公司名称
		 map.put("money",accounts.getTfnaAuditedamount());//核账金额
		 if(StringUtil.isNotEmpty(accounts.getTfnaContractno())){
			 map.put("hascontract", Constants.Y);
		 }else{
			 map.put("hascontract", Constants.N);
		 }
		 return map;
	 }

	 public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		 String flowid = (String) data.get("flowid");
		 String status = (String) data.get("status");
		 TfNuclearAccounts lf = tfNuclearAccountsService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfNuclearAccountsService.saveOrUpdate(lf);
		 //添加流水
		 String applynum = financeService.getApplyNumByContractNum(lf.getTfnaContractno());
		 //添加到流水
		 financeService.addFlowing(lf.getTfnaAuditedamount(),lf.getBsncode(), lf.getId(), lf.getTfnaCompany(),applynum,lf.getTfnaContractno(), financeService.getLoginUser().getUsername());

	 }

	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfNuclearAccounts lf = tfNuclearAccountsService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfNuclearAccountsService.saveOrUpdate(lf);
		 System.out.println("===================leaveflow====callback======================");
		 return Result.ok();
	 }

	 /**
	  * 审批完成
	  * @param id
	  */
//	 public void getApplyMapOver(String id) {
//		 TfNuclearAccounts lf = tfNuclearAccountsService.getById(id);
//		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
//			 //添加到流水
//			 financeService.addFlowing(lf.getTfnaLoanamount().subtract(lf.getTfnaAuditedamount()),lf.getBsncode(), lf.getId(), lf.getTfnaCompany(), lf.getCreateBy());
//			 addAmountByBook(lf.getTfnaContractno());
//		 }
//		 String url = "/finance/tfNuclearAccounts/queryById?id="+id;//单据信息
//	 }

	 /**
	  * 合同台账
	  * @param lf
	  */
	 private void addAmountByBook(TfNuclearAccounts lf) {
		 try{
		 	 //获取合同
			 TfContract contract = financeService.getContractByNum(lf.getTfnaContractno());
			 //获取台账
			 QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
			 wrapper.eq("tfsb_cnum",lf.getTfnaContractno());
			 TfStandingBook book = tfStandingBookService.getOne(wrapper);
			 /**
			  *  台账主表
			  */
			 //======>产值
			 BigDecimal outval = financeService.getcostobj(lf.getTfnaContractno());//产值(累计审核产值)
			 book.setTfsbOval(outval);
			 //======>已付
			 BigDecimal alreadyamount = book.getTfsbAmountpaid().subtract(lf.getTfnaReturn());//合同台账的已付金额-退还金额
			 book.setTfsbAmountpaid(alreadyamount);
			 //======>未付
			 //未付金额
			 BigDecimal unamount = BigDecimal.ZERO;
			 //取结算单
			 BigDecimal statementsur = financeService.getStatement(lf.getTfnaContractno(),null);
			 if(statementsur.compareTo(BigDecimal.ZERO) > 0 ){
				 //结算 - 已付
				 unamount =  BigDecimalUtil.safeSubtract(false,statementsur,alreadyamount);
			 }else{
				 //获取产值
				 BigDecimal repval = financeService.getcostobj(lf.getTfnaContractno());
				 if(repval.compareTo(BigDecimal.ZERO) == 0){
					 //合同金额 - 已付金额
					 unamount = BigDecimalUtil.safeSubtract(false,contract.getTfcAmount(),alreadyamount);
				 }else{
					 //产值 - 已付
					 unamount =  BigDecimalUtil.safeSubtract(false,repval,alreadyamount);
				 }
			 }
			 book.setTfsbUamount(unamount);
			 tfStandingBookService.updateById(book);
			 /**
			  * 台账子表
			  */
			 //获取子表
			 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(lf.getId());
			 List<TfCostobject> contractObjList = tfCostobjectService.selectByMainId(contract.getId());
			 for (TfCostobject cost : costobjectList) {
				 TfCostobject costboot = financeService.setBookCost(cost,contractObjList,contract,lf.getId(), cost.getTfcoRamount().negate(), Constants.ACCOUNTS);
				 costboot.setTfcoInfotypeid(book.getId());
				 tfCostobjectService.save(costboot);
			 }
		 }catch (Exception e){
		 	log.info(e.getMessage());
		 	log.info(Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]","").replaceAll(",","\n"));
		 }

	 }



    /**
    * 导出excel
    *
    * @param request
    * @param tfNuclearAccounts
    */
    @RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfNuclearAccountsList")
    public ModelAndView exportXls(HttpServletRequest request, TfNuclearAccounts tfNuclearAccounts) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfNuclearAccounts> queryWrapper = QueryGenerator.initQueryWrapper(tfNuclearAccounts, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfNuclearAccounts> queryList = tfNuclearAccountsService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfNuclearAccounts> tfNuclearAccountsList = new ArrayList<TfNuclearAccounts>();
      if(oConvertUtils.isEmpty(selections)) {
          tfNuclearAccountsList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfNuclearAccountsList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfNuclearAccountsPage> pageList = new ArrayList<TfNuclearAccountsPage>();
      for (TfNuclearAccounts main : tfNuclearAccountsList) {
          TfNuclearAccountsPage vo = new TfNuclearAccountsPage();
          BeanUtils.copyProperties(main, vo);
          List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
          vo.setTfCostobjectList(tfCostobjectList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "核账单列表");
      mv.addObject(NormalExcelConstants.CLASS, TfNuclearAccountsPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("核账单数据", "导出人:"+sysUser.getRealname(), "核账单"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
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
              List<TfNuclearAccountsPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfNuclearAccountsPage.class, params);
              for (TfNuclearAccountsPage page : list) {
                  TfNuclearAccounts po = new TfNuclearAccounts();
                  BeanUtils.copyProperties(page, po);
                  tfNuclearAccountsService.saveMain(po, page.getTfCostobjectList());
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
