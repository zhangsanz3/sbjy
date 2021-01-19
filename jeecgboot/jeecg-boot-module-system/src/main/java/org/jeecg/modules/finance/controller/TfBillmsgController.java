package org.jeecg.modules.finance.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.oConvertUtils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.finance.entity.TfBillmsg;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfBillmsgService;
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

 /**
 * @Description: 单据信息
 * @Author: jeecg-boot
 * @Date:   2020-06-27
 * @Version: V1.0
 */
@Api(tags="单据信息")
@RestController
@RequestMapping("/finance/tfBillmsg")
@Slf4j
public class TfBillmsgController extends JeecgController<TfBillmsg, ITfBillmsgService> {
	@Autowired
	private ITfBillmsgService tfBillmsgService;
	 @Autowired
	 private IFinanceService financeService;
	/**
	 * 分页列表查询
	 *
	 * @param tfBillmsg
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "单据信息-分页列表查询")
	@ApiOperation(value="单据信息-分页列表查询", notes="单据信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfBillmsg tfBillmsg,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfBillmsg> queryWrapper = QueryGenerator.initQueryWrapper(tfBillmsg, req.getParameterMap());
		queryWrapper.eq("tfb_user",JwtUtil.getUserNameByToken(req));
		queryWrapper.orderByDesc("tfb_status");
		Page<TfBillmsg> page = new Page<TfBillmsg>(pageNo, pageSize);
		
		IPage<TfBillmsg> pageList = tfBillmsgService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfBillmsg
	 * @return
	 */
	@AutoLog(value = "单据信息-添加")
	@ApiOperation(value="单据信息-添加", notes="单据信息-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfBillmsg tfBillmsg) {
		tfBillmsgService.save(tfBillmsg);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfBillmsg
	 * @return
	 */
	@AutoLog(value = "单据信息-编辑")
	@ApiOperation(value="单据信息-编辑", notes="单据信息-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfBillmsg tfBillmsg) {
		tfBillmsgService.updateById(tfBillmsg);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单据信息-通过id删除")
	@ApiOperation(value="单据信息-通过id删除", notes="单据信息-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfBillmsgService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "单据信息-批量删除")
	@ApiOperation(value="单据信息-批量删除", notes="单据信息-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfBillmsgService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单据信息-通过id查询")
	@ApiOperation(value="单据信息-通过id查询", notes="单据信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfBillmsg tfBillmsg = tfBillmsgService.getById(id);
		if(tfBillmsg==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfBillmsg);
	}

	@AutoLog(value = "单据信息-修改状态")
	@ApiOperation(value="单据信息-修改状态", notes="单据信息-修改状态")
	@GetMapping(value = "/changestatus")
	public Result<?> 修改状态(@RequestParam(name="id",required=true) String id) {
		TfBillmsg tfBillmsg = tfBillmsgService.getById(id);
		if(tfBillmsg==null) {
			return Result.ok();
		}
		tfBillmsg.setTfbStatus(Constants.STATUS_OK);
		tfBillmsg.setTfbTime(new Date());
		tfBillmsgService.updateById(tfBillmsg);
		return Result.ok(tfBillmsg);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfBillmsg
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfBillmsg tfBillmsg) {
        return super.exportXls(request, tfBillmsg, TfBillmsg.class, "单据信息");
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
        return super.importExcel(request, response, TfBillmsg.class);
    }

}
