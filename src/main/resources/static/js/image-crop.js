document.addEventListener('DOMContentLoaded', function() {
    // 获取DOM元素
    const imageUpload = document.getElementById('imageUpload');
    const cropX = document.getElementById('cropX');
    const cropY = document.getElementById('cropY');
    const cropWidth = document.getElementById('cropWidth');
    const cropHeight = document.getElementById('cropHeight');
    const outputFormat = document.getElementById('outputFormat');
    const aspectRatio = document.getElementById('aspectRatio');
    const cropButton = document.getElementById('cropImage');
    const resetButton = document.getElementById('resetImage');
    const downloadButton = document.getElementById('downloadImage');
    const previewContainer = document.getElementById('previewContainer');
    const cropBox = document.getElementById('cropBox');
    
    // 变量定义
    let originalFile = null;
    let originalImageUrl = null;
    let croppedImageUrl = null;
    let imageInfo = null;
    let isDragging = false;
    let isResizing = false;
    let dragStartX = 0;
    let dragStartY = 0;
    let cropBoxStartX = 0;
    let cropBoxStartY = 0;
    let resizeStartWidth = 0;
    let resizeStartHeight = 0;
    
    // 图片上传处理
    imageUpload.addEventListener('change', function(e) {
        const file = e.target.files[0];
        if (!file) return;
        
        // 验证文件类型
        if (!file.type.match('image.*')) {
            alert('请选择图片文件！');
            return;
        }
        
        originalFile = file;
        originalImageUrl = URL.createObjectURL(file);
        
        // 显示原始图片
        displayImage(originalImageUrl);
        
        // 重置裁剪参数
        resetCropParameters();
        
        // 启用按钮
        cropButton.disabled = false;
        resetButton.disabled = false;
        downloadButton.disabled = true;
        
        // 显示裁剪框
        showCropBox();
    });
    
    // 显示图片
    function displayImage(imageUrl) {
        const img = document.createElement('img');
        img.src = imageUrl;
        img.style.maxWidth = '100%';
        img.style.maxHeight = '100%';
        img.style.objectFit = 'contain';
        
        previewContainer.innerHTML = '';
        previewContainer.appendChild(img);
    }
    
    // 显示裁剪框
    function showCropBox() {
        const img = previewContainer.querySelector('img');
        if (!img) return;
        
        // 等待图片加载完成
        img.onload = function() {
            const imgRect = img.getBoundingClientRect();
            const containerRect = previewContainer.getBoundingClientRect();
            
            // 计算图片在容器中的实际位置和大小
            const imgWidth = img.offsetWidth;
            const imgHeight = img.offsetHeight;
            const imgLeft = (containerRect.width - imgWidth) / 2;
            const imgTop = (containerRect.height - imgHeight) / 2;
            
            // 设置裁剪框初始位置和大小（图片中心1/2区域）
            const initialWidth = Math.min(imgWidth * 0.5, 200);
            const initialHeight = Math.min(imgHeight * 0.5, 200);
            const initialX = imgLeft + (imgWidth - initialWidth) / 2;
            const initialY = imgTop + (imgHeight - initialHeight) / 2;
            
            cropBox.style.left = initialX + 'px';
            cropBox.style.top = initialY + 'px';
            cropBox.style.width = initialWidth + 'px';
            cropBox.style.height = initialHeight + 'px';
            cropBox.style.display = 'block';
            
            // 更新裁剪参数
            updateCropParameters(initialX, initialY, initialWidth, initialHeight, imgWidth, imgHeight, imgLeft, imgTop);
            
            // 添加拖拽和调整大小事件
            setupCropBoxEvents(imgLeft, imgTop, imgWidth, imgHeight);
        };
    }
    
    // 设置裁剪框事件
    function setupCropBoxEvents(imgLeft, imgTop, imgWidth, imgHeight) {
        // 裁剪框拖拽
        cropBox.addEventListener('mousedown', function(e) {
            if (e.target.classList.contains('resize-handle')) {
                // 调整大小
                isResizing = true;
                resizeStartWidth = parseInt(cropBox.style.width);
                resizeStartHeight = parseInt(cropBox.style.height);
            } else {
                // 拖拽
                isDragging = true;
                cropBoxStartX = parseInt(cropBox.style.left);
                cropBoxStartY = parseInt(cropBox.style.top);
            }
            
            dragStartX = e.clientX;
            dragStartY = e.clientY;
            e.preventDefault();
        });
        
        document.addEventListener('mousemove', function(e) {
            if (isDragging) {
                const deltaX = e.clientX - dragStartX;
                const deltaY = e.clientY - dragStartY;
                
                let newLeft = cropBoxStartX + deltaX;
                let newTop = cropBoxStartY + deltaY;
                
                // 限制在图片范围内
                newLeft = Math.max(imgLeft, Math.min(newLeft, imgLeft + imgWidth - parseInt(cropBox.style.width)));
                newTop = Math.max(imgTop, Math.min(newTop, imgTop + imgHeight - parseInt(cropBox.style.height)));
                
                cropBox.style.left = newLeft + 'px';
                cropBox.style.top = newTop + 'px';
                
                // 更新裁剪参数
                updateCropParameters(newLeft, newTop, parseInt(cropBox.style.width), parseInt(cropBox.style.height), imgWidth, imgHeight, imgLeft, imgTop);
            } else if (isResizing) {
                const deltaX = e.clientX - dragStartX;
                const deltaY = e.clientY - dragStartY;
                
                let newWidth = resizeStartWidth + deltaX;
                let newHeight = resizeStartHeight + deltaY;
                
                // 如果固定宽高比
                if (aspectRatio.checked) {
                    const aspectRatioValue = resizeStartWidth / resizeStartHeight;
                    newHeight = newWidth / aspectRatioValue;
                }
                
                // 限制最小和最大尺寸
                newWidth = Math.max(50, Math.min(newWidth, imgWidth + imgLeft - parseInt(cropBox.style.left)));
                newHeight = Math.max(50, Math.min(newHeight, imgHeight + imgTop - parseInt(cropBox.style.top)));
                
                cropBox.style.width = newWidth + 'px';
                cropBox.style.height = newHeight + 'px';
                
                // 更新裁剪参数
                updateCropParameters(parseInt(cropBox.style.left), parseInt(cropBox.style.top), newWidth, newHeight, imgWidth, imgHeight, imgLeft, imgTop);
            }
        });
        
        document.addEventListener('mouseup', function() {
            isDragging = false;
            isResizing = false;
        });
    }
    
    // 更新裁剪参数
    function updateCropParameters(boxLeft, boxTop, boxWidth, boxHeight, imgWidth, imgHeight, imgLeft, imgTop) {
        // 计算相对于图片的坐标和尺寸
        const relativeX = Math.max(0, boxLeft - imgLeft);
        const relativeY = Math.max(0, boxTop - imgTop);
        
        // 计算相对于原图的比例坐标
        const img = previewContainer.querySelector('img');
        const scaleX = img.naturalWidth / imgWidth;
        const scaleY = img.naturalHeight / imgHeight;
        
        const x = Math.round(relativeX * scaleX);
        const y = Math.round(relativeY * scaleY);
        const width = Math.round(boxWidth * scaleX);
        const height = Math.round(boxHeight * scaleY);
        
        // 更新输入框
        cropX.value = x;
        cropY.value = y;
        cropWidth.value = width;
        cropHeight.value = height;
    }
    
    // 重置裁剪参数
    function resetCropParameters() {
        cropX.value = 0;
        cropY.value = 0;
        cropWidth.value = 100;
        cropHeight.value = 100;
        cropBox.style.display = 'none';
    }
    
    // 裁剪按钮点击事件
    cropButton.addEventListener('click', function() {
        if (!originalFile) {
            alert('请先上传图片！');
            return;
        }
        
        // 创建FormData
        const formData = new FormData();
        formData.append('image', originalFile);
        formData.append('x', cropX.value);
        formData.append('y', cropY.value);
        formData.append('width', cropWidth.value);
        formData.append('height', cropHeight.value);
        formData.append('outputFormat', outputFormat.value);
        
        // 显示加载状态
        cropButton.disabled = true;
        cropButton.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> 裁剪中...';
        
        // 发送请求
        fetch('/api/image-crop/crop', {
            method: 'POST',
            body: formData
        })
        .then(response => {
            if (!response.ok) {
                throw new Error('裁剪失败');
            }
            return response.blob();
        })
        .then(blob => {
            // 创建URL并显示裁剪后的图片
            croppedImageUrl = URL.createObjectURL(blob);
            displayImage(croppedImageUrl);
            
            // 隐藏裁剪框
            cropBox.style.display = 'none';
            
            // 启用下载按钮
            downloadButton.disabled = false;
            
            // 获取裁剪信息
            getCropInfo();
        })
        .catch(error => {
            console.error('裁剪失败:', error);
            alert('裁剪失败，请重试！');
        })
        .finally(() => {
            // 恢复按钮状态
            cropButton.disabled = false;
            cropButton.innerHTML = '裁剪图片';
        });
    });
    
    // 获取裁剪信息
    function getCropInfo() {
        if (!originalFile) return;
        
        const formData = new FormData();
        formData.append('image', originalFile);
        formData.append('x', cropX.value);
        formData.append('y', cropY.value);
        formData.append('width', cropWidth.value);
        formData.append('height', cropHeight.value);
        formData.append('outputFormat', outputFormat.value);
        
        fetch('/api/image-crop/info', {
            method: 'POST',
            body: formData
        })
        .then(response => {
            if (!response.ok) {
                throw new Error('获取信息失败');
            }
            return response.json();
        })
        .then(data => {
            imageInfo = data;
            displayImageInfo();
        })
        .catch(error => {
            console.error('获取信息失败:', error);
        });
    }
    
    // 显示图片信息
    function displayImageInfo() {
        if (!imageInfo) return;
        
        // 创建信息显示区域
        let infoDiv = document.getElementById('imageInfo');
        if (!infoDiv) {
            infoDiv = document.createElement('div');
            infoDiv.id = 'imageInfo';
            infoDiv.className = 'mt-3 p-3 bg-light rounded';
            document.querySelector('#imageCropTool .row').appendChild(infoDiv);
        }
        
        infoDiv.innerHTML = `
            <h5>图片信息</h5>
            <div class="row">
                <div class="col-md-6">
                    <p><strong>原始尺寸:</strong> ${imageInfo.originalWidth} × ${imageInfo.originalHeight} px</p>
                    <p><strong>原始大小:</strong> ${formatFileSize(imageInfo.originalSize)}</p>
                    <p><strong>原始格式:</strong> ${imageInfo.originalFormat}</p>
                </div>
                <div class="col-md-6">
                    <p><strong>裁剪尺寸:</strong> ${imageInfo.croppedWidth} × ${imageInfo.croppedHeight} px</p>
                    <p><strong>裁剪位置:</strong> (${imageInfo.cropX}, ${imageInfo.cropY})</p>
                    <p><strong>输出格式:</strong> ${imageInfo.outputFormat}</p>
                </div>
            </div>
        `;
    }
    
    // 格式化文件大小
    function formatFileSize(bytes) {
        if (bytes === 0) return '0 Bytes';
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }
    
    // 重置按钮点击事件
    resetButton.addEventListener('click', function() {
        // 重置所有状态
        originalFile = null;
        originalImageUrl = null;
        croppedImageUrl = null;
        imageInfo = null;
        
        // 重置UI
        imageUpload.value = '';
        previewContainer.innerHTML = '<p class="text-muted">图片预览区域</p>';
        cropBox.style.display = 'none';
        
        // 移除图片信息
        const infoDiv = document.getElementById('imageInfo');
        if (infoDiv) {
            infoDiv.remove();
        }
        
        // 重置裁剪参数
        resetCropParameters();
        
        // 禁用按钮
        cropButton.disabled = true;
        resetButton.disabled = true;
        downloadButton.disabled = true;
    });
    
    // 下载按钮点击事件
    downloadButton.addEventListener('click', function() {
        if (!croppedImageUrl) {
            alert('没有可下载的图片！');
            return;
        }
        
        // 创建下载链接
        const a = document.createElement('a');
        a.href = croppedImageUrl;
        
        // 确定文件扩展名
        let extension = 'png'; // 默认
        if (outputFormat.value !== 'original' && originalFile) {
            extension = outputFormat.value;
        } else if (originalFile) {
            const originalName = originalFile.name;
            const lastDotIndex = originalName.lastIndexOf('.');
            if (lastDotIndex > -1) {
                extension = originalName.substring(lastDotIndex + 1);
            }
        }
        
        // 设置下载文件名
        a.download = `cropped-image.${extension}`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
    });
    
    // 裁剪参数输入框变化事件
    [cropX, cropY, cropWidth, cropHeight].forEach(input => {
        input.addEventListener('change', function() {
            // 这里可以添加验证逻辑
            // 确保裁剪区域在有效范围内
        });
    });
});