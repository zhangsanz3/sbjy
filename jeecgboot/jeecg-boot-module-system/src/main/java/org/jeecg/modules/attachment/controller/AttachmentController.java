package org.jeecg.modules.attachment.controller;

import java.util.Arrays;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.attachment.entity.Attachment;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.attachment.service.IAttachmentService;
import org.jeecg.modules.flow.entity.FlowInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

 /**
 * @Description: 附件表
 * @Author: jeecg-boot
 * @Date:   2020-05-27
 * @Version: V1.0
 */
@Api(tags="附件表")
@RestController
@RequestMapping("/attachment")
@Slf4j
public class AttachmentController extends JeecgController<Attachment, IAttachmentService> {
	@Autowired
	private IAttachmentService attachmentService;
	
	/**
	 * 分页列表查询
	 *
	 * @param attachment
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "附件表-分页列表查询")
	@ApiOperation(value="附件表-分页列表查询", notes="附件表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Attachment attachment,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Attachment> queryWrapper = QueryGenerator.initQueryWrapper(attachment, req.getParameterMap());
		Page<Attachment> page = new Page<Attachment>(pageNo, pageSize);
		IPage<Attachment> pageList = attachmentService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param attachment
	 * @return
	 */
	@AutoLog(value = "附件表-添加")
	@ApiOperation(value="附件表-添加", notes="附件表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Attachment attachment) {
		attachmentService.save(attachment);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param attachment
	 * @return
	 */
	@AutoLog(value = "附件表-编辑")
	@ApiOperation(value="附件表-编辑", notes="附件表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Attachment attachment) {
		attachmentService.updateById(attachment);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "附件表-通过id删除")
	@ApiOperation(value="附件表-通过id删除", notes="附件表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="filename",required=true) String filename) {
		try {
			int ext = filename.lastIndexOf(".");
			if(ext!=-1) {
				filename = filename.substring(0,ext);
			}
			if(filename==null||filename==""||filename.length()<13) {
				return Result.error("删除失败！");
			}
			attachmentService.remove(new LambdaQueryWrapper<Attachment>().likeRight(Attachment::getFilename, filename));
		}catch(Exception e) {
			e.printStackTrace();
			return Result.error("删除失败！");
		}
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "附件表-批量删除")
	@ApiOperation(value="附件表-批量删除", notes="附件表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.attachmentService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "附件表-通过id查询")
	@ApiOperation(value="附件表-通过id查询", notes="附件表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Attachment attachment = attachmentService.getById(id);
		if(attachment==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(attachment);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param attachment
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Attachment attachment) {
        return super.exportXls(request, attachment, Attachment.class, "附件表");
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
        return super.importExcel(request, response, Attachment.class);
    }

}
