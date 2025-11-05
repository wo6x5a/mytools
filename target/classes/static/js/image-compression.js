// 图片压缩工具JavaScript
document.addEventListener('DOMContentLoaded', function() {
    const imageUpload = document.getElementById('imageUpload');
    const compressionQuality = document.getElementById('compressionQuality');
    const compressionQualityValue = document.getElementById('compressionQualityValue');
    const outputFormat = document.getElementById('outputFormat');
    const compressImage = document.getElementById('compressImage');
    const previewContainer = document.getElementById('previewContainer');
    const resetImage = document.getElementById('resetImage');
    const downloadImage = document.getElementById('downloadImage');
    
    let originalFile = null;
    let compressedImageUrl = null;
    let imageInfo = null;
    
    // 更新压缩质量显示
    compressionQuality.addEventListener('input', function() {
        compressionQualityValue.textContent = this.value + '%';
    });
    
    // 图片上传处理
    imageUpload.addEventListener('change', function(e) {
        const file = e.target.files[0];
        if (file && file.type.startsWith('image/')) {
            originalFile = file;
            const reader = new FileReader();
            reader.onload = function(event) {
                displayImage(event.target.result);
                compressImage.disabled = false;
                resetImage.disabled = false;
            };
            reader.readAsDataURL(file);
        }
    });
    
    // 压缩图片
    compressImage.addEventListener('click', function() {
        if (!originalFile) return;
        
        const quality = compressionQuality.value / 100;
        const format = outputFormat.value;
        
        // 显示加载状态
        compressImage.disabled = true;
        compressImage.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> 压缩中...';
        
        // 创建FormData
        const formData = new FormData();
        formData.append('file', originalFile);
        formData.append('quality', quality);
        formData.append('outputFormat', format);
        
        // 发送请求到后端API
        fetch('/api/image-compression/compress', {
            method: 'POST',
            body: formData
        })
        .then(response => {
            if (!response.ok) {
                return response.json().then(data => {
                    throw new Error(data.message || '压缩失败');
                });
            }
            return response.blob();
        })
        .then(blob => {
            // 创建URL并显示压缩后的图片
            compressedImageUrl = URL.createObjectURL(blob);
            displayImage(compressedImageUrl);
            downloadImage.disabled = false;
            
            // 获取压缩信息
            getCompressionInfo(originalFile, quality, format);
        })
        .catch(error => {
            console.error('压缩失败:', error);
            alert('压缩失败: ' + error.message);
        })
        .finally(() => {
            // 恢复按钮状态
            compressImage.disabled = false;
            compressImage.innerHTML = '压缩图片';
        });
    });
    
    // 获取压缩信息
    function getCompressionInfo(file, quality, format) {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('quality', quality);
        formData.append('outputFormat', format);
        
        fetch('/api/image-compression/info', {
            method: 'POST',
            body: formData
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                imageInfo = data.data;
                displayImageInfo();
            } else {
                console.error('获取压缩信息失败:', data.message);
            }
        })
        .catch(error => {
            console.error('获取压缩信息失败:', error);
        });
    }
    
    // 显示图片
    function displayImage(imageSrc) {
        previewContainer.innerHTML = `<img src="${imageSrc}" class="img-fluid" alt="预览图片">`;
    }
    
    // 显示图片信息
    function displayImageInfo() {
        if (!imageInfo) return;
        
        const originalSize = formatFileSize(imageInfo.originalSize);
        const compressedSize = formatFileSize(imageInfo.compressedSize);
        const compressionRatio = imageInfo.compressionRatio.toFixed(2);
        
        const infoHtml = `
            <div class="mt-3 p-3 bg-light rounded">
                <h6>图片信息</h6>
                <div class="row">
                    <div class="col-6">
                        <small class="text-muted">原始大小:</small>
                        <p class="mb-1">${originalSize}</p>
                    </div>
                    <div class="col-6">
                        <small class="text-muted">压缩后大小:</small>
                        <p class="mb-1">${compressedSize}</p>
                    </div>
                    <div class="col-6">
                        <small class="text-muted">压缩率:</small>
                        <p class="mb-1">${compressionRatio}%</p>
                    </div>
                    <div class="col-6">
                        <small class="text-muted">输出格式:</small>
                        <p class="mb-1">${imageInfo.outputFormat.toUpperCase()}</p>
                    </div>
                </div>
            </div>
        `;
        
        // 在预览容器下方添加信息
        const existingInfo = previewContainer.nextElementSibling;
        if (existingInfo && existingInfo.classList.contains('mt-3')) {
            existingInfo.remove();
        }
        
        const infoDiv = document.createElement('div');
        infoDiv.innerHTML = infoHtml;
        previewContainer.parentNode.insertBefore(infoDiv.firstElementChild, previewContainer.nextSibling);
    }
    
    // 格式化文件大小
    function formatFileSize(bytes) {
        if (bytes === 0) return '0 Bytes';
        
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }
    
    // 重置图片
    resetImage.addEventListener('click', function() {
        if (originalFile) {
            const reader = new FileReader();
            reader.onload = function(event) {
                displayImage(event.target.result);
            };
            reader.readAsDataURL(originalFile);
        }
        
        compressedImageUrl = null;
        imageInfo = null;
        downloadImage.disabled = true;
        
        // 移除图片信息
        const existingInfo = previewContainer.nextElementSibling;
        if (existingInfo && existingInfo.classList.contains('mt-3')) {
            existingInfo.remove();
        }
    });
    
    // 下载图片
    downloadImage.addEventListener('click', function() {
        if (!compressedImageUrl) return;
        
        const link = document.createElement('a');
        link.href = compressedImageUrl;
        
        // 确定文件名和扩展名
        const originalFileName = originalFile.name;
        const fileNameWithoutExt = originalFileName.substring(0, originalFileName.lastIndexOf('.'));
        const extension = outputFormat.value === 'original' ? 
            originalFileName.substring(originalFileName.lastIndexOf('.') + 1) : 
            outputFormat.value;
        
        link.download = `compressed_${fileNameWithoutExt}.${extension}`;
        link.click();
    });
});