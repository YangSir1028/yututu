package com.yupi.yupicturebackend.manager.cache;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.yupicturebackend.model.dto.picture.PictureQueryRequest;
import com.yupi.yupicturebackend.model.entity.Picture;
import com.yupi.yupicturebackend.model.vo.PictureVO;
import com.yupi.yupicturebackend.service.PictureService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Service
public class PictureCacheManager
        extends MultiLevelCacheTemplate<Page<PictureVO>> {


    @Resource
    private PictureService pictureService;


    private PictureQueryRequest pictureQueryRequest;

    private HttpServletRequest request;



    public Page<PictureVO> getPicturePage(
            PictureQueryRequest pictureQueryRequest,
            HttpServletRequest request
    ){

        this.pictureQueryRequest = pictureQueryRequest;
        this.request = request;


        String queryCondition =
                JSONUtil.toJsonStr(pictureQueryRequest);


        String hashKey =
                DigestUtils.md5DigestAsHex(
                        queryCondition.getBytes()
                );


        String cacheKey =
                "yupicture:listPictureVOByPage:"
                        + hashKey;


        return execute(cacheKey);
    }



    @Override
    protected Page<PictureVO> queryData() {


        Page<Picture> picturePage =
                pictureService.page(
                        new Page<>(
                                pictureQueryRequest.getCurrent(),
                                pictureQueryRequest.getPageSize()
                        ),
                        pictureService
                                .getQueryWrapper(
                                        pictureQueryRequest
                                )
                );


        return pictureService
                .getPictureVOPage(
                        picturePage,
                        request
                );
    }



    @Override
    protected String serialize(Page<PictureVO> data) {

        return JSONUtil.toJsonStr(data);
    }



    @Override
    protected Page<PictureVO> deserialize(String value) {

        return JSONUtil.toBean(
                value,
                Page.class
        );
    }
}