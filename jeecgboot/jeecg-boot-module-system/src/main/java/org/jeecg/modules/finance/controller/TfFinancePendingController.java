package org.jeecg.modules.finance.controller;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.util.Constants;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 出纳待办
 * @Author: jeecg-boot
 * @Date:   2020-06-03
 * @Version: V1.0
 */
@Api(tags="出纳待办")
@RestController
@RequestMapping("/finance/tfFinancePending")
@Slf4j
public class TfFinancePendingController extends JeecgController<TfFinancePending, ITfFinancePendingService> {
	@Autowired
	private ITfFinancePendingService tfFinancePendingService;
	 @Autowired
	 private ITfFcapitalService tfFcapitalService;
	 @Autowired
	 private ITfReimbursementService tfReimbursementService;
	 @Autowired
	 private ITfFinanceIncomeService tfFinanceIncomeService;
	 @Autowired
	 private ITfNuclearAccountsService tfNuclearAccountsService;
	 @Autowired
	 private ITfLoanService tfLoanService;
	@Autowired
 	private IFinanceService financeService;
	 @Autowired
	 private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private ITfFinanceDeductionService tfFinanceDeductionService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinancePending
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "出纳待办-分页列表查询")
	@ApiOperation(value="出纳待办-分页列表查询", notes="出纳待办-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinancePendingList")
	public Result<?> queryPageList(TfFinancePending tfFinancePending,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinancePending> queryWrapper = QueryGenerator.initQueryWrapper(tfFinancePending, req.getParameterMap());
		
		Page<TfFinancePending> page = new Page<TfFinancePending>(pageNo, pageSize);
		IPage<TfFinancePending> pageList = tfFinancePendingService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinancePending
	 * @return
	 */
	@AutoLog(value = "出纳待办-添加")
	@ApiOperation(value="出纳待办-添加", notes="出纳待办-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinancePending tfFinancePending) {
		tfFinancePendingService.save(tfFinancePending);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfFinancePending
	 * @return
	 */
	@AutoLog(value = "出纳待办-编辑")
	@ApiOperation(value="出纳待办-编辑", notes="出纳待办-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinancePending tfFinancePending) {
		tfFinancePendingService.updateById(tfFinancePending);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "出纳待办-通过id删除")
	@ApiOperation(value="出纳待办-通过id删除", notes="出纳待办-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinancePendingService.removeById(id);
		return Result.ok("删除成功!");
	}

	 @AutoLog(value = "出纳待办-办理")
	 @ApiOperation(value="出纳待办-办理", notes="出纳待办-办理")
	 @GetMapping(value = "/charesTdo")
	 public Result<?> charesTdo(@RequestParam(name="id",required=true) String id) {
		 TfFinancePending pending = tfFinancePendingService.getById(id);
		 if(pending.getTffpStatus().equals(Constants.STATUS_OK)){
			 return Result.ok("成功!");
		 }
		 pending.setTffpStatus(Constants.STATUS_OK);
		 pending.setTffpTodo(new Date());
		 tfFinancePendingService.updateById(pending);
		 updateBook(pending);
		 return Result.ok("成功!");
	 }

	 //添加付款时间给合同台账
	 private void updateBook(TfFinancePending lf) {
		 try {
		 	financeService.PendingUpdateCostByInfotypeId(lf.getTffpInfotypeid());
		 }catch (Exception e){
			 log.info(Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]","").replaceAll(",","\n"));
		 }
	 }


	 /**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "出纳待办-批量删除")
	@ApiOperation(value="出纳待办-批量删除", notes="出纳待办-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfFinancePendingService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询charesTdo
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "出纳待办-通过id查询")
	@ApiOperation(value="出纳待办-通过id查询", notes="出纳待办-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinancePending tfFinancePending = tfFinancePendingService.getById(id);
		if(tfFinancePending==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinancePending);
	}



	 @AutoLog(value = "手动同步到出纳表")
	 @ApiOperation(value="手动同步到出纳表", notes="手动同步到出纳表")
	 @GetMapping(value = "/syinpeng")
	 public Result<?> syinpeng() {
		//出纳代办
		 List<TfFinancePending> pelist = tfFinancePendingService.list();
		 Set<String> set = new HashSet<>();
		 for(TfFinancePending lf : pelist){
			 set.add(lf.getTffpNum());
		 }
		//扣款
		 QueryWrapper<TfFinanceDeduction> wapper = new QueryWrapper<>();
		 getdeductionwapper(wapper);
		 List<TfFinanceDeduction> delist = tfFinanceDeductionService.list(wapper);
		 for (TfFinanceDeduction tfFinanceDeduction: delist){
		 	 if(set.contains(tfFinanceDeduction.getTffcNum())){
		 	 	continue;
			 }
			 financeService.addCashierTodo(tfFinanceDeduction.getTffdAmount(), tfFinanceDeduction.getBsncode(), tfFinanceDeduction.getTffdCompany(), tfFinanceDeduction.getTffcTitle(), tfFinanceDeduction.getTffcNum(),tfFinanceDeduction.getId());
		 }
		 //资金单
		 QueryWrapper<TfFcapital>fcawapper = new QueryWrapper<>();
		 getdeductionwapper(fcawapper);
		 List<TfFcapital> fcalist = tfFcapitalService.list(fcawapper);
		 for (TfFcapital tfFcapital: fcalist){
			 if(set.contains(tfFcapital.getTffcNum())){
				 continue;
			 }
			 financeService.addCashierTodo(tfFcapital.getTffcAmount(), tfFcapital.getBsncode(), tfFcapital.getTffcCompany(), tfFcapital.getTffcTitle(), tfFcapital.getTffcNum(),tfFcapital.getId());
		 }
		 //报销
		 QueryWrapper<TfReimbursement> reawapper = new QueryWrapper<>();
		 getdeductionwapper(reawapper);
		 List<TfReimbursement> relist = tfReimbursementService.list(reawapper);
		 for (TfReimbursement lf: relist){
			 if(set.contains(lf.getTfrNum())){
				 continue;
			 }
			 financeService.addCashierTodo(lf.getTfrAmount(), lf.getBsncode(), lf.getCompany(), lf.getTfrTitle(), lf.getTfrNum(),lf.getId());
		 }
		 //借款
		 QueryWrapper<TfLoan> loanwapper = new QueryWrapper<>();
		 getdeductionwapper(loanwapper);
		 List<TfLoan> loanlist = tfLoanService.list(loanwapper);
		 for (TfLoan loan: loanlist){
			 if(set.contains(loan.getTflNum())){
				 continue;
			 }
			 financeService.addCashierTodo(loan.getTflAmount(), loan.getBsncode(), loan.getTflCompany(), loan.getTflTitle(), loan.getTflNum(),loan.getId());
		 }
		 //清账
		 QueryWrapper<TfNuclearAccounts> clearwapper = new QueryWrapper<>();
		 getdeductionwapper(clearwapper);
		 List<TfNuclearAccounts> clearlist = tfNuclearAccountsService.list(clearwapper);
		 for (TfNuclearAccounts lf: clearlist){
			 if(set.contains(lf.getTfnaNum())){
				 continue;
			 }
			 financeService.addCashierTodo(lf.getTfnaAuditedamount(), lf.getBsncode(), lf.getTfnaCompany(), lf.getTfnaTitle(), lf.getTfnaNum(),lf.getId());
		 }
		 //收入
		 QueryWrapper<TfFinanceIncome> incomewapper = new QueryWrapper<>();
		 getdeductionwapper(incomewapper);
		 List<TfFinanceIncome> incomelist = tfFinanceIncomeService.list(incomewapper);
		 for (TfFinanceIncome tfFinanceIncome: incomelist){
			 if(set.contains(tfFinanceIncome.getTffiNum())){
				 continue;
			 }
			 financeService.addCashierTodo(tfFinanceIncome.getTffiAmount(), tfFinanceIncome.getBsncode(), tfFinanceIncome.getTffiCompany(), tfFinanceIncome.getTffiTitle(), tfFinanceIncome.getTffiNum(),tfFinanceIncome.getId());
		 }

		 return Result.ok();
	 }

	 private void getdeductionwapper(QueryWrapper wapper){
		 wapper.eq("flowstatus", Constants.FLOWABLE_PASS);
		 wapper.gt("create_time", "2021-05-25");
	 }

	 /**
    * 导出excel
    *
    * @param request
    * @param tfFinancePending
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinancePending tfFinancePending) {
        return super.exportXls(request, tfFinancePending, TfFinancePending.class, "出纳待办");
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
        return super.importExcel(request, response, TfFinancePending.class);
    }

}
