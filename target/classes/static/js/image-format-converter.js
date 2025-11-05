// 图片格式转换工具JavaScript
document.addEventListener('DOMContentLoaded', function() {
    const imageInput = document.getElementById('imageInput');
    const targetFormat = document.getElementById('targetFormat');
    const quality = document.getElementById('quality');
    const qualityValue = document.getElementById('qualityValue');
    const convertFormat = document.getElementById('convertFormat');
    const previewContainer = document.getElementById('previewContainer');
    const resetImage = document.getElementById('resetImage');
    const downloadImage = document.getElementById('downloadImage');
    
    let originalFile = null;
    let convertedImageUrl = null;
    let imageInfo = null;
    
    // 格式选项
    const formatOptions = [
        { value: 'jpeg', label: 'JPEG', icon: '🖼️' },
        { value: 'jpg', label: 'JPG', icon: '🖼️' },
        { value: 'png', label: 'PNG', icon: '🖼️' },
        { value: 'gif', label: 'GIF', icon: '🖼️' }
    ];
    
    // 验证文件类型
    function validateFileType(file) {
        const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif'];
        return validTypes.includes(file.type);
    }
    
    // 更新质量显示
    quality.addEventListener('input', function() {
        qualityValue.textContent = this.value + '%';
    });
    
    // 图片上传处理
    imageInput.addEventListener('change', function(e) {
        const file = e.target.files[0];
        if (file) {
            // 验证文件类型
            if (!validateFileType(file)) {
                alert('请选择有效的图片文件 (JPEG, JPG, PNG, GIF)');
                return;
            }
            
            // 验证文件大小 (10MB限制)
            if (file.size > 10 * 1024 * 1024) {
                alert('文件大小不能超过10MB');
                return;
            }
            
            originalFile = file;
            const reader = new FileReader();
            reader.onload = function(event) {
                displayImage(event.target.result);
                convertFormat.disabled = false;
                resetImage.disabled = false;
            };
            reader.readAsDataURL(file);
        }
    });
    
    // 拖放处理
    const uploadArea = document.querySelector('.upload-area');
    
    if (uploadArea) {
        ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
            uploadArea.addEventListener(eventName, preventDefaults, false);
        });
        
        function preventDefaults(e) {
            e.preventDefault();
            e.stopPropagation();
        }
        
        ['dragenter', 'dragover'].forEach(eventName => {
            uploadArea.addEventListener(eventName, highlight, false);
        });
        
        ['dragleave', 'drop'].forEach(eventName => {
            uploadArea.addEventListener(eventName, unhighlight, false);
        });
        
        function highlight() {
            uploadArea.classList.add('drag-over');
        }
        
        function unhighlight() {
            uploadArea.classList.remove('drag-over');
        }
        
        uploadArea.addEventListener('drop', handleDrop, false);
        
        function handleDrop(e) {
            const dt = e.dataTransfer;
            const files = dt.files;
            
            if (files.length) {
                const file = files[0];
                
                // 验证文件类型
                if (!validateFileType(file)) {
                    alert('请选择有效的图片文件 (JPEG, JPG, PNG, GIF)');
                    return;
                }
                
                // 验证文件大小 (10MB限制)
                if (file.size > 10 * 1024 * 1024) {
                    alert('文件大小不能超过10MB');
                    return;
                }
                
                originalFile = file;
                const reader = new FileReader();
                reader.onload = function(event) {
                    displayImage(event.target.result);
                    convertFormat.disabled = false;
                    resetImage.disabled = false;
                };
                reader.readAsDataURL(file);
            }
        }
    }
    
    // 转换图片格式
    convertFormat.addEventListener('click', async function() {
        if (!originalFile) {
            alert('请先选择图片');
            return;
        }
        
        const selectedFormat = document.querySelector('input[name="format"]:checked');
        if (!selectedFormat) {
            alert('请选择目标格式');
            return;
        }
        
        const targetFormat = selectedFormat.value;
        const qualityValue = quality.value / 100;
        
        // 显示进度条
        const progressContainer = document.getElementById('progressContainer');
        const progressBar = document.getElementById('progressBar');
        
        if (progressContainer && progressBar) {
            progressContainer.style.display = 'block';
            progressBar.style.width = '0%';
        }
        
        try {
            const formData = new FormData();
            formData.append('file', originalFile);
            formData.append('outputFormat', targetFormat);
            formData.append('quality', qualityValue);
            
            const xhr = new XMLHttpRequest();
            
            // 进度更新
            xhr.upload.addEventListener('progress', function(e) {
                if (e.lengthComputable && progressBar) {
                    const percentComplete = (e.loaded / e.total) * 100;
                    progressBar.style.width = percentComplete + '%';
                }
            });
            
            // 处理响应
            xhr.addEventListener('load', function() {
                if (xhr.status === 200) {
                    // 处理二进制数据响应
                    const contentType = xhr.getResponseHeader('Content-Type');
                    if (contentType && contentType.includes('application/octet-stream')) {
                        // 直接处理二进制数据
                        const blob = new Blob([xhr.response], { type: `image/${targetFormat}` });
                        convertedImageUrl = URL.createObjectURL(blob);
                        
                        // 获取文件信息
                        const contentDisposition = xhr.getResponseHeader('Content-Disposition');
                        let filename = 'converted_image';
                        if (contentDisposition) {
                            const filenameMatch = contentDisposition.match(/filename="(.+)"/);
                            if (filenameMatch) {
                                filename = filenameMatch[1];
                            }
                        }
                        
                        // 创建图片信息
                        imageInfo = {
                            originalFormat: originalFile.type.split('/')[1],
                            convertedFormat: targetFormat,
                            originalSize: originalFile.size,
                            convertedSize: blob.size,
                            sizeChange: blob.size > originalFile.size ? 
                                `+${formatFileSize(blob.size - originalFile.size)} (+${((blob.size - originalFile.size) / originalFile.size * 100).toFixed(1)}%)` 
                                : `${formatFileSize(originalFile.size - blob.size)} (-${((originalFile.size - blob.size) / originalFile.size * 100).toFixed(1)}%)`
                        };
                        
                        displayImage(convertedImageUrl);
                        displayImageInfo();
                        downloadImage.disabled = false;
                    } else {
                        // 处理JSON响应
                        try {
                            const response = JSON.parse(xhr.responseText);
                            if (response.success === false) {
                                alert('转换失败: ' + (response.message || '未知错误'));
                            } else {
                                displayConversionResult(response);
                            }
                        } catch (e) {
                            alert('转换失败: 服务器返回格式错误');
                        }
                    }
                    
                    if (progressContainer) {
                        progressContainer.style.display = 'none';
                    }
                } else {
                    try {
                        const errorResponse = JSON.parse(xhr.responseText);
                        alert('转换失败: ' + (errorResponse.message || '未知错误'));
                    } catch (e) {
                        alert('转换失败: 服务器错误 (' + xhr.status + ')');
                    }
                    if (progressContainer) {
                        progressContainer.style.display = 'none';
                    }
                }
            });
            
            // 错误处理
            xhr.addEventListener('error', function() {
                alert('转换失败: 网络错误');
                if (progressContainer) {
                    progressContainer.style.display = 'none';
                }
            });
            
            xhr.open('POST', '/api/image-format-converter/convert');
            xhr.responseType = 'blob'; // 设置响应类型为blob以处理二进制数据
            xhr.send(formData);
            
        } catch (error) {
            console.error('转换失败:', error);
            alert('转换失败: ' + error.message);
            if (progressContainer) {
                progressContainer.style.display = 'none';
            }
        }
    });
    
    // 获取转换信息
    function getConversionInfo(file, outputFormat, quality) {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('outputFormat', outputFormat);
        formData.append('quality', quality);
        
        fetch('/api/image-format-converter/info', {
            method: 'POST',
            body: formData
        })
        .then(response => {
            if (!response.ok) {
                throw new Error('获取转换信息失败');
            }
            return response.json();
        })
        .then(data => {
            // 更新图片信息
            imageInfo = {
                originalFormat: data.originalFormat,
                convertedFormat: data.outputFormat,
                originalSize: data.originalSize,
                convertedSize: data.convertedSize,
                sizeChange: data.formatChanged ? 
                    `${data.sizeDifference > 0 ? '+' : ''}${formatFileSize(Math.abs(data.sizeDifference))} (${data.sizeChangePercent > 0 ? '+' : ''}${data.sizeChangePercent.toFixed(1)}%)` 
                    : '格式未改变'
            };
            displayImageInfo();
        })
        .catch(error => {
            console.error('获取转换信息失败:', error);
        });
    }
    
    // 显示图片
    function displayImage(imageSrc) {
        previewContainer.innerHTML = `<img src="${imageSrc}" class="img-fluid" alt="预览图片">`;
        previewContainer.style.display = 'block';
    }
    
    // 显示图片信息
    function displayImageInfo() {
        if (!imageInfo) return;
        
        const originalSize = formatFileSize(imageInfo.originalSize);
        const convertedSize = formatFileSize(imageInfo.convertedSize);
        const originalFormat = imageInfo.originalFormat.toUpperCase();
        const convertedFormat = imageInfo.convertedFormat.toUpperCase();
        
        const infoHtml = `
            <div class="mt-3">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0">图片信息</h5>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-md-6">
                                <p><strong>原始格式:</strong> ${originalFormat}</p>
                                <p><strong>原始大小:</strong> ${originalSize}</p>
                            </div>
                            <div class="col-md-6">
                                <p><strong>转换格式:</strong> ${convertedFormat}</p>
                                <p><strong>转换大小:</strong> ${convertedSize}</p>
                            </div>
                        </div>
                        <div class="mt-2">
                            <p><strong>大小变化:</strong> ${imageInfo.sizeChange}</p>
                        </div>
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
    
    // 显示转换结果
    function displayConversionResult(data) {
        // 显示转换后的图片
        const convertedImageData = data.convertedImageData;
        const blob = new Blob([convertedImageData], { type: `image/${data.outputFormat}` });
        convertedImageUrl = URL.createObjectURL(blob);
        
        displayImage(convertedImageUrl);
        
        // 显示图片信息
        imageInfo = {
            originalFormat: data.originalFormat,
            convertedFormat: data.outputFormat,
            originalSize: data.originalSize,
            convertedSize: data.convertedSize,
            sizeChange: data.formatChanged ? 
                `${data.sizeDifference > 0 ? '+' : ''}${formatFileSize(Math.abs(data.sizeDifference))} (${data.sizeChangePercent > 0 ? '+' : ''}${data.sizeChangePercent.toFixed(1)}%)` 
                : '格式未改变'
        };
        displayImageInfo();
        
        downloadImage.disabled = false;
        
        // 滚动到结果区域
        previewContainer.scrollIntoView({ behavior: 'smooth' });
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
        originalFile = null;
        convertedImageUrl = null;
        imageInfo = null;
        
        previewContainer.innerHTML = '';
        previewContainer.style.display = 'none';
        
        convertFormat.disabled = true;
        downloadImage.disabled = true;
        resetImage.disabled = true;
        
        // 重置文件输入
        imageInput.value = '';
        
        // 移除图片信息
        const existingInfo = previewContainer.nextElementSibling;
        if (existingInfo && existingInfo.classList.contains('mt-3')) {
            existingInfo.remove();
        }
    });
    
    // 下载图片
    downloadImage.addEventListener('click', function() {
        if (!convertedImageUrl) return;
        
        const link = document.createElement('a');
        link.href = convertedImageUrl;
        
        // 确定文件名和扩展名
        const originalFileName = originalFile.name;
        const fileNameWithoutExt = originalFileName.substring(0, originalFileName.lastIndexOf('.'));
        const selectedFormat = document.querySelector('input[name="format"]:checked');
        const format = selectedFormat ? selectedFormat.value : 'png';
        
        link.download = `converted_${fileNameWithoutExt}.${format}`;
        link.click();
    });
});