package org.jeecg.modules.finance.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.checkerframework.checker.units.qual.C;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.util.BigDecimalUtil;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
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
 * @Description: 合同台账
 * @Author: jeecg-boot
 * @Date:   2020-06-15
 * @Version: V1.0
 */
@Api(tags="合同台账")
@RestController
@RequestMapping("/finance/tfStandingBook")
@Slf4j
public class TfStandingBookController extends JeecgController<TfStandingBook, ITfStandingBookService> {
	@Autowired
	private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private ITfFinanceCostobjectService tfFinanceCostobjectService;
	 @Autowired
	 private ITfContractManagementService tfContractManagementService;
	 @Autowired
	 private ITfFinanceSettlementService tfFinanceSettlementService;
	 @Autowired
	 private ITfFinanceDeductionService tfFinanceDeductionService;
	 @Autowired
	 private ITfLoanService tfLoanService;
	 @Autowired
	 private ITfReimbursementService tfReimbursementService;
	 @Autowired
	 private ITfNuclearAccountsService tfNuclearAccountsService;
	 @Autowired
	 private IFinanceService financeService;
	/**
	 * 分页列表查询
	 *
	 * @param tfStandingBook
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同台账-分页列表查询")
	@ApiOperation(value="合同台账-分页列表查询", notes="合同台账-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfStandingBookList")
	public Result<?> queryPageList(TfStandingBook tfStandingBook,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfStandingBook> queryWrapper = QueryGenerator.initQueryWrapper(tfStandingBook, req.getParameterMap());
		queryWrapper.orderByDesc("tfsb_ctype");
		queryWrapper.orderByDesc("tfsb_cnum");
		Page<TfStandingBook> page = new Page<TfStandingBook>(pageNo, pageSize);
		IPage<TfStandingBook> pageList = tfStandingBookService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfStandingBook
	 * @return
	 */
	@AutoLog(value = "合同台账-添加")
	@ApiOperation(value="合同台账-添加", notes="合同台账-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfStandingBook tfStandingBook) {
		tfStandingBookService.save(tfStandingBook);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfStandingBook
	 * @return
	 */
	@AutoLog(value = "合同台账-编辑")
	@ApiOperation(value="合同台账-编辑", notes="合同台账-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfStandingBook tfStandingBook) {
		tfStandingBookService.updateById(tfStandingBook);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同台账-通过id删除")
	@ApiOperation(value="合同台账-通过id删除", notes="合同台账-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfStandingBookService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同台账-批量删除")
	@ApiOperation(value="合同台账-批量删除", notes="合同台账-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfStandingBookService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同台账-通过id查询")
	@ApiOperation(value="合同台账-通过id查询", notes="合同台账-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfStandingBook tfStandingBook = tfStandingBookService.getById(id);
		if(tfStandingBook==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfStandingBook);
	}

	 /**
	  * 获取合同台账的子表数据
	  */
	 @AutoLog(value = "合同台账-子表数据")
	 @ApiOperation(value="合同台账-子表数据", notes="合同台账-子表数据")
	 @GetMapping(value = "/queryChildData")
	 public Result<?> queryChildData(@RequestParam(name="id",required=true) String id) {
	 	List<TfFinanceCostobject> costlist = tfFinanceCostobjectService.list();
	 	Map<String,String> map = new HashMap<>();
		for (TfFinanceCostobject cost: costlist) {
			map.put(cost.getId(),cost.getTffcConstname());
		}
		Map<String,String> codemap = financeService.getDictByCode(Constants.BSNCODE);
	 	 List<TfCostobject> list = tfStandingBookService.queryChildData(id);
		 for (TfCostobject obj: list) {
		 	String name = obj.getTfcoName();
		 	String val = map.get(name);
		 	if(StringUtil.isEmpty(val)){
		 		val = name;
			}
			obj.setTfcoName(val);
		 	if(StringUtil.isNotEmpty(obj.getTfcoInfotype())){
				obj.setTfcoInfotype(codemap.get(obj.getTfcoInfotype()));
			}
		 }
		 if(list==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.ok(list);
	 }

	 /**
	  * 获取某合同号下的单项成本对象的剩余
	  * @param contractnum
	  * @return
	  */
	 @AutoLog(value = "获取单项成本对象剩余=>合同号")
	 @ApiOperation(value="获取单项成本对象剩余=>合同号", notes="获取单项成本对象剩余=>合同号")
	 @GetMapping(value = "/costsur")
	 public Result<?> costsur(@RequestParam(name="contractnum",required=true) String contractnum) {
		 TfContract contract = financeService.getContractByNum(contractnum);
		 if(contract == null || !contract.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 return Result.error("未找到单据,失败!");
		 }
		 //获取子表
		 List<TfCostobject> list  = tfCostobjectService.selectByMainId(contract.getId());
		 Map<String,BigDecimal> costMap = new HashMap<>();
		 for (TfCostobject cost : list) {
		 	costMap.put(cost.getTfcoName(), cost.getTfcoAmount());
		 }
		 //1.借款
		 BigDecimal lallamount = BigDecimal.ZERO;
		 Map<String,BigDecimal> lmap = new HashMap<>();
		 Map<String,BigDecimal> lcmap = new HashMap<>();
		 QueryWrapper<TfLoan> lwapper = new QueryWrapper<>();
		 lwapper.eq("tfl_contractnum", contractnum);
		 lwapper.eq("flowstatus", Constants.FLOWABLE_PASS);
		 List<TfLoan> loanlist = tfLoanService.list(lwapper);
		 for (TfLoan l : loanlist) {
			 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(l.getId());
			 for (TfCostobject cost : costobjectList) {
				 lcmap.put(cost.getTfcoName(), cost.getTfcoAmount());
				 lmap.put(cost.getTfcoName(), cost.getTfcoAmount());
				 lallamount = BigDecimalUtil.safeAdd(lallamount, cost.getTfcoAmount());
			 }
		 }
		 //2.获取所有的报销单
		 QueryWrapper<TfReimbursement> rwapper = new QueryWrapper<>();
		 rwapper.eq("tfr_contractno", contractnum);
		 rwapper.eq("flowstatus", Constants.FLOWABLE_PASS);
		 List<TfReimbursement> Rlist = tfReimbursementService.list(rwapper);
		 for (TfReimbursement r : Rlist) {
			 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(r.getId());
			 for (TfCostobject cost : costobjectList) {
				 BigDecimal camount = costMap.get(cost.getTfcoName());
				 if(camount == null){
				 	continue;
				 }
				 BigDecimal sur = BigDecimalUtil.safeSubtract(camount, cost.getTfcoAmount());
				 costMap.put(cost.getTfcoName(), sur);
			 }
		 }
		 //3.获取所有的核账单
		 BigDecimal callamount = BigDecimal.ZERO;
		 QueryWrapper<TfNuclearAccounts> cwapper = new QueryWrapper<>();
		 cwapper.eq("tfna_contractno", contractnum);
		 cwapper.eq("flowstatus", Constants.FLOWABLE_PASS);
		 List<TfNuclearAccounts> clist = tfNuclearAccountsService.list(cwapper);
		 for (TfNuclearAccounts c : clist) {
			 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(c.getId());
			 for (TfCostobject cost : costobjectList) {
				 BigDecimal lamount = lcmap.get(cost.getTfcoName());
				 if(lamount == null){
				 	continue;
				 }
				 BigDecimal sur = BigDecimalUtil.safeSubtract(lamount,cost.getTfcoAudited());
				 lcmap.put(cost.getTfcoName(), sur);
			 }
		 }
		 //判断 借款总额 = 清账总额
		 if(BigDecimalUtil.safeSubtract(false,lallamount,callamount) == BigDecimal.ZERO
				 && lallamount != BigDecimal.ZERO){
		 	if(BigDecimalUtil.safeSubtract(false,contract.getTfcAmount(),lallamount) == BigDecimal.ZERO){
				Set<String> set = costMap.keySet();
				for (String cname: set) {
					costMap.put(cname, BigDecimal.ZERO);
				}
			}else{
				Set<String> set = costMap.keySet();
				for (String cname: set) {
					BigDecimal camount = costMap.get(cname);
					BigDecimal lsuramount = lmap.get(cname);
					if(lsuramount == null){
						continue;
					}
					BigDecimal csur = BigDecimalUtil.safeSubtract(camount, lsuramount);
					costMap.put(cname, csur);
				}
			}

		 }else{
			 Set<String> set = costMap.keySet();
			 for (String cname: set) {
				 BigDecimal camount = costMap.get(cname);
				 BigDecimal lsuramount = lcmap.get(cname);
				 if(lsuramount == null){
					 continue;
				 }
				 BigDecimal csur = BigDecimalUtil.safeSubtract(camount, lsuramount);
				 costMap.put(cname, csur);
			 }
		 }

		 return Result.ok(costMap);
	 }


	 /**
	  * 重新计算合同台账
	  * @param id
	  * @param contractnum
	  * @return
	  */
	 @AutoLog(value = "合同台账-重新计算")
	 @ApiOperation(value="合同台账-重新计算", notes="合同台账-重新计算")
	 @GetMapping(value = "/rsujbook")
	 public Result<?>  rsujbook(@RequestParam(name="id",required=true) String id,
							   @RequestParam(name="contractnum",required=true) String contractnum) {
		 TfContract contract = financeService.getContractByNum(contractnum);
		 if (contract == null) {
			 return Result.error("为找到合同审批单,合同台账计算失败!");
		 }
		 TfStandingBook book = tfStandingBookService.getById(id);
		 //基本数据同步
		 addContract(book, contract);
		 try {
			 /**
			  * ==============> 计算合同台账的数据
			  */
			 /*
			  * 1.已付金额
			  */
			 BigDecimal alreadyamount = financeService.getPaidByContractNum(contractnum);
			 book.setTfsbAmountpaid(alreadyamount);
			 /*
			  * 2.未付金额
			  */
			 BigDecimal unamount = BigDecimal.ZERO;//未付金额
			 QueryWrapper<TfFinanceSettlement> wrapper = new QueryWrapper<TfFinanceSettlement>();
			 wrapper.eq("tffs_contract", contractnum);
			 TfFinanceSettlement statement = tfFinanceSettlementService.getOne(wrapper);
			 if (statement == null) {//无结算金额
				 //获取产值
				 BigDecimal repval = financeService.getcostobj(contractnum);
				 /*
				  * 3. 产值
				  */
				 book.setTfsbOval(repval);
				 if (repval.compareTo(BigDecimal.ZERO) == 0) {
					 //合同金额 - 已付金额
					 unamount = BigDecimalUtil.safeSubtract(false, contract.getTfcAmount(), alreadyamount);
				 } else {
					 //产值 - 已付
					 unamount = BigDecimalUtil.safeSubtract(false, repval, alreadyamount);
				 }
			 } else {
				 book.setTfsbSamount(statement.getTffsSamount());
				 //结算 - 已付
				 unamount = BigDecimalUtil.safeSubtract(false, statement.getTffsSamount(), alreadyamount);
			 }
			 book.setTfsbUamount(unamount);
			 /*
			  * 4. 扣款金额
			  */
			 QueryWrapper<TfFinanceDeduction> dwrapper = new QueryWrapper<TfFinanceDeduction>();
			 dwrapper.eq("tffd_cnum", contractnum);
			 List<TfFinanceDeduction> list = tfFinanceDeductionService.list(dwrapper);
			 BigDecimal damount = BigDecimal.ZERO;
			 if (list.size() > 0) {
				 for (TfFinanceDeduction d : list) {
					 BigDecimal amount = d.getTffdAmount();
					 damount = BigDecimalUtil.safeAdd(damount, amount);
				 }
			 }
			 book.setTfsbDamount(damount);
			 /**
			  * 添加子项
			  */
			 //1.获取所有的借款单
			 QueryWrapper<TfLoan> lwapper = new QueryWrapper<>();
			 lwapper.eq("tfl_contractnum", contractnum);
			 lwapper.eq("flowstatus", Constants.FLOWABLE_PASS);
			 List<TfLoan> loanlist = tfLoanService.list(lwapper);
			 for (TfLoan l : loanlist) {
				 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(l.getId());
				 List<TfCostobject> contractObjList = tfCostobjectService.selectByMainId(contract.getId());
				 for (TfCostobject cost : costobjectList) {
					 TfCostobject costboot = financeService.setBookCost(cost, contractObjList, contract, l.getId(), cost.getTfcoAmount(), Constants.LOAN);
					 costboot.setTfcoInfotypeid(book.getId());
					 tfCostobjectService.save(costboot);
				 }
			 }
			 //2.获取所有的报销单
			 QueryWrapper<TfReimbursement> rwapper = new QueryWrapper<>();
			 rwapper.eq("tfr_contractno", contractnum);
			 rwapper.eq("flowstatus", Constants.FLOWABLE_PASS);
			 List<TfReimbursement> Rlist = tfReimbursementService.list(rwapper);
			 for (TfReimbursement r : Rlist) {
				 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(r.getId());
				 List<TfCostobject> contractObjList = tfCostobjectService.selectByMainId(contract.getId());
				 //获取
				 for (TfCostobject cost : costobjectList) {
					 TfCostobject costboot = financeService.setBookCost(cost, contractObjList, contract, r.getId(), cost.getTfcoAmount(), Constants.REIMBURSEMENT);
					 costboot.setTfcoInfotypeid(book.getId());
					 tfCostobjectService.save(costboot);
				 }
			 }
			 //3.获取所有的核账单
			 QueryWrapper<TfNuclearAccounts> cwapper = new QueryWrapper<>();
			 cwapper.eq("tfna_contractno", contractnum);
			 cwapper.eq("flowstatus", Constants.FLOWABLE_PASS);
			 List<TfNuclearAccounts> clist = tfNuclearAccountsService.list(cwapper);
			 for (TfNuclearAccounts c : clist) {
				 List<TfCostobject> costobjectList = tfCostobjectService.selectByMainId(c.getId());
				 List<TfCostobject> contractObjList = tfCostobjectService.selectByMainId(contract.getId());
				 for (TfCostobject cost : costobjectList) {
					 TfCostobject costboot = financeService.setBookCost(cost, contractObjList, contract, c.getId(), cost.getTfcoRamount().negate(), Constants.ACCOUNTS);
					 costboot.setTfcoInfotypeid(book.getId());
					 tfCostobjectService.save(costboot);
				 }
			 }
			 tfStandingBookService.updateById(book);
		 }catch (Exception e){
		 	e.printStackTrace();
			 return Result.error("台账数据重新计算失败");
		 }
		 return Result.ok("台账数据重新计算成功");
	 }


	 private void addContract(TfStandingBook book, TfContract TfContract){
		 try {
			 book.setTfsbCnum(TfContract.getTfcProjectnum());
			 book.setCurrentYear(LocalDate.now().getYear()+"");
			 book.setTfsbCnum(TfContract.getTfcProjectnum());
			 book.setTfsbCompany(TfContract.getTfcCompany());
			 book.setTfsbPname(TfContract.getTfcProjectname());
			 book.setTfsbCname(TfContract.getTfcContractname());
			 book.setTfsbPb(TfContract.getTfcCompanyb());
			 book.setTfsbContext(TfContract.getTfcContext());
			 book.setTfsbCtype(TfContract.getTfcProjectclassify());
			 book.setTfsbPayterm(TfContract.getTfcPaymentterms());
			 book.setTfsbCamount(TfContract.getTfcAmount());
			 book.setTfsbPtax(TfContract.getTfcUcontractprice());
			 book.setTfsbIntax(TfContract.getTfcAmounttax());
			 //查询合同管理
			 QueryWrapper<TfContractManagement> wrapper = new QueryWrapper<TfContractManagement>();
			 wrapper.eq("tfcm_num",TfContract.getTfcProjectnum());
			 TfContractManagement entity = tfContractManagementService.getOne(wrapper);
			 book.setTfsbSigningtime(entity.getTfcmDate());
			 book.setTfsbWarrant(entity.getTfcmDeposit());
			 book.setTfsbWarranttime(entity.getTfcmPaytime());
			 book.setTfsbCertificatenum(entity.getTfcmLandnum());
			 book.setTfsbConstruction(entity.getTfcmCertificate());
			 book.setTfsbStamptax(entity.getTfcmTax());
			 book.setTfsbStampamount(entity.getTfcmPtax());
		 }catch (Exception e){
			 log.info("\n--------->异常:"
					 + Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]", "").replaceAll(",", "\n--->"));
		 }
	 }


	 /**
    * 导出excel
    *
    * @param request
    * @param tfStandingBook
    */
    @RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfStandingBookList")
    public ModelAndView exportXls(HttpServletRequest request, TfStandingBook tfStandingBook) {
        return super.exportXls(request, tfStandingBook, TfStandingBook.class, "合同台账");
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
        return super.importExcel(request, response, TfStandingBook.class);
    }

}
