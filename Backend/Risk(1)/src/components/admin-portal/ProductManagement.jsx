// // // import React, { useEffect, useState } from 'react';
// // // import { productAPI } from '../../utils/api';
// // // import { INSURANCE_TYPES } from '../../utils/constants';
 
// // // export default function ProductManagement() {
// // //   const [products, setProducts] = useState([]);
// // //   const [loading, setLoading] = useState(true);
// // //   const [showForm, setShowForm] = useState(false);
// // //   const [editingId, setEditingId] = useState(null);
  
// // //   // Changed from single string to object for field-specific errors
// // //   const [errors, setErrors] = useState({});
  
// // //   const [formData, setFormData] = useState({
// // //     name: '',
// // //     description: '',
// // //     basePrice: '',
// // //     minCoverage: '',
// // //     maxCoverage: ''
// // //   });
 
// // //   useEffect(() => {
// // //     const loadProducts = async () => {
// // //       try {
// // //         const response = await productAPI.getAll();
// // //         const data = response.data || [];
// // //         setProducts(data);
// // //       } catch (err) {
// // //         console.error('Failed to load products:', err);
// // //       } finally {
// // //         setLoading(false);
// // //       }
// // //     };
// // //     loadProducts();
// // //   }, []);
 
// // //   // New Validation Logic
// // //   const validate = (name, value, currentData) => {
// // //     const newErrors = { ...errors };
// // //     const dataToCheck = { ...currentData, [name]: value };
    
// // //     const basePrice = parseFloat(dataToCheck.basePrice) || 0;
// // //     const min = parseFloat(dataToCheck.minCoverage) || 0;
// // //     const max = parseFloat(dataToCheck.maxCoverage) || 0;
 
// // //     // 1. Check if Min or Max Coverage exceeds Base Price
// // //     if (name === 'minCoverage' || name === 'basePrice') {
// // //       if (min > basePrice) {
// // //         newErrors.minCoverage = 'Min Coverage cannot be greater than Base Price';
// // //       } else {
// // //         delete newErrors.minCoverage;
// // //       }
// // //     }
 
// // //     if (name === 'maxCoverage' || name === 'basePrice') {
// // //       if (max > basePrice) {
// // //         newErrors.maxCoverage = 'Max Coverage cannot be greater than Base Price';
// // //       } else {
// // //         delete newErrors.maxCoverage;
// // //       }
// // //     }
 
// // //     // 2. Check if Min is greater than Max
// // //     // We only check this if both values exist and we aren't currently clearing one
// // //     if (min > 0 && max > 0) {
// // //       if (min > max) {
// // //         // You can attach this error to either field, putting it on Min for now
// // //         newErrors.minCoverage = 'Min Coverage cannot be greater than Max Coverage';
// // //       } else if (min <= basePrice) { 
// // //         // Clear logic: if min is valid vs max AND valid vs basePrice, remove error
// // //         if (newErrors.minCoverage === 'Min Coverage cannot be greater than Max Coverage') {
// // //             delete newErrors.minCoverage;
// // //         }
// // //       }
// // //     }
 
// // //     setErrors(newErrors);
// // //   };
 
// // //   const handleChange = (e) => {
// // //     const { name, value } = e.target;
    
// // //     // Validate instantly as user types
// // //     validate(name, value, formData);
    
// // //     setFormData(prev => ({ ...prev, [name]: value }));
// // //   };
 
// // //   const handleSubmit = async (e) => {
// // //     e.preventDefault();
    
// // //     // Prevent submit if there are errors
// // //     if (Object.keys(errors).length > 0) {
// // //       alert("Please fix the errors in the form before saving.");
// // //       return;
// // //     }
 
// // //     try {
// // //       if (editingId) {
// // //         await productAPI.update(editingId, formData);
// // //         setProducts(prev => prev.map(p => p.id === editingId ? { ...p, ...formData } : p));
// // //         alert('Product updated successfully!');
// // //       } else {
// // //         const response = await productAPI.create(formData);
// // //         const newProduct = response.data || response;
// // //         setProducts(prev => [...prev, { ...formData, id: newProduct.id, ...newProduct }]);
// // //         alert('Product created successfully!');
// // //       }
// // //       resetForm();
// // //     } catch (err) {
// // //       alert('Error saving product');
// // //     }
// // //   };
 
// // //   const handleEdit = (product) => {
// // //     setFormData({
// // //       name: product.name,
// // //       description: product.description,
// // //       basePrice: product.basePrice,
// // //       minCoverage: product.minCoverage,
// // //       maxCoverage: product.maxCoverage
// // //     });
// // //     setEditingId(product.id);
// // //     setErrors({}); // Clear errors on open
// // //     setShowForm(true);
// // //   };
 
// // //   const handleDelete = async (productId) => {
// // //     if (window.confirm('Are you sure you want to delete this product?')) {
// // //       try {
// // //         await productAPI.delete(productId);
// // //         setProducts(prev => prev.filter(p => p.id !== productId));
// // //         alert('Product deleted successfully!');
// // //       } catch (err) {
// // //         alert('Error deleting product');
// // //       }
// // //     }
// // //   };
 
// // //   const resetForm = () => {
// // //     setFormData({ name: '', description: '', basePrice: '', minCoverage: '', maxCoverage: '' });
// // //     setEditingId(null);
// // //     setErrors({});
// // //     setShowForm(false);
// // //   };
 
// // //   return (
// // //     <div className="space-y-6">
// // //       <div className="flex justify-between items-center flex-wrap gap-4">
// // //         <h1 className="text-2xl md:text-3xl font-bold">Product Management</h1>
// // //         <button
// // //           onClick={() => setShowForm(!showForm)}
// // //           className="btn-primary"
// // //         >
// // //           {showForm ? 'Cancel' : '+ New Product'}
// // //         </button>
// // //       </div>
 
// // //       {/* Product Form */}
// // //       {showForm && (
// // //         <div className="card">
// // //           <div className="card-header">
// // //             <h2 className="text-xl font-bold">{editingId ? 'Edit Product' : 'Add New Product'}</h2>
// // //           </div>
// // //           <div className="card-body">
// // //             <form onSubmit={handleSubmit} className="space-y-4">
// // //               <div className="form-group">
// // //                 <label>Product Name</label>
// // //                 <input
// // //                   type="text"
// // //                   name="name"
// // //                   value={formData.name}
// // //                   onChange={handleChange}
// // //                   required
// // //                 />
// // //               </div>
// // //               <div className="form-group">
// // //                 <label>Description</label>
// // //                 <textarea
// // //                   name="description"
// // //                   value={formData.description}
// // //                   onChange={handleChange}
// // //                   rows="3"
// // //                 />
// // //               </div>
// // //               <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
// // //                 <div className="form-group">
// // //                   <label>Base Price</label>
// // //                   <input
// // //                     type="text" 
// // //                     name="basePrice"
// // //                     value={formData.basePrice}
// // //                     onChange={handleChange}
// // //                     required
// // //                   />
// // //                 </div>
                
// // //                 <div className="form-group">
// // //                   <label>Min Coverage</label>
// // //                   <input
// // //                     type="text"
// // //                     name="minCoverage"
// // //                     value={formData.minCoverage}
// // //                     onChange={handleChange}
// // //                     className={errors.minCoverage ? "border-red-500" : ""}
// // //                   />
// // //                   {/* Error Message for Min Coverage */}
// // //                   {errors.minCoverage && (
// // //                     <p className="text-red-500 text-xs mt-1">{errors.minCoverage}</p>
// // //                   )}
// // //                 </div>
 
// // //                 <div className="form-group">
// // //                   <label>Max Coverage</label>
// // //                   <input
// // //                     type="text"
// // //                     name="maxCoverage"
// // //                     value={formData.maxCoverage}
// // //                     onChange={handleChange}
// // //                     className={errors.maxCoverage ? "border-red-500" : ""}
// // //                   />
// // //                    {/* Error Message for Max Coverage */}
// // //                    {errors.maxCoverage && (
// // //                     <p className="text-red-500 text-xs mt-1">{errors.maxCoverage}</p>
// // //                   )}
// // //                 </div>
// // //               </div>
// // //               <div className="flex gap-2">
// // //                 <button 
// // //                   type="submit" 
// // //                   className="btn-success"
// // //                   // Disable button if there are errors
// // //                   disabled={Object.keys(errors).length > 0} 
// // //                   style={{ opacity: Object.keys(errors).length > 0 ? 0.5 : 1 }}
// // //                 >
// // //                   {editingId ? 'Update Product' : 'Create Product'}
// // //                 </button>
// // //                 <button type="button" onClick={resetForm} className="btn-secondary">
// // //                   Reset
// // //                 </button>
// // //               </div>
// // //             </form>
// // //           </div>
// // //         </div>
// // //       )}
 
// // //       {/* Products Table */}
// // //       <div className="card">
// // //         <div className="card-header">
// // //           <h2 className="text-xl font-bold">Products ({products.length})</h2>
// // //         </div>
// // //         <div className="card-body">
// // //           {loading ? (
// // //             <p className="text-center text-gray-600">Loading products...</p>
// // //           ) : products.length === 0 ? (
// // //             <p className="text-gray-600">No products yet.</p>
// // //           ) : (
// // //             <div className="overflow-x-auto">
// // //               <table className="w-full">
// // //                 <thead>
// // //                   <tr className="border-b">
// // //                     <th className="text-left py-2">Name</th>
// // //                     <th className="text-left py-2 hidden sm:table-cell">Description</th>
// // //                     <th className="text-left py-2">Base Price</th>
// // //                     <th className="text-left py-2 hidden md:table-cell">Min Coverage</th>
// // //                     <th className="text-left py-2">Actions</th>
// // //                   </tr>
// // //                 </thead>
// // //                 <tbody>
// // //                   {products.map(product => (
// // //                     <tr key={product.id} className="border-b hover:bg-gray-50">
// // //                       <td className="py-3 font-semibold">{product.name}</td>
// // //                       <td className="py-3 hidden sm:table-cell text-sm text-gray-600">
// // //                         {product.description?.substring(0, 40)}...
// // //                       </td>
// // //                       <td className="py-3 font-bold text-primary">₹{product.basePrice}</td>
// // //                       <td className="py-3 hidden md:table-cell text-sm">₹{product.minCoverage}</td>
// // //                       <td className="py-3 flex gap-2">
// // //                         <button
// // //                           onClick={() => handleEdit(product)}
// // //                           className="btn-secondary text-sm"
// // //                         >
// // //                           Edit
// // //                         </button>
// // //                         <button
// // //                           onClick={() => handleDelete(product.id)}
// // //                           className="btn-danger text-sm"
// // //                         >
// // //                           Delete
// // //                         </button>
// // //                       </td>
// // //                     </tr>
// // //                   ))}
// // //                 </tbody>
// // //               </table>
// // //             </div>
// // //           )}
// // //         </div>
// // //       </div>
// // //     </div>
// // //   );
// // // }
// // import React, { useEffect, useState } from 'react';
// // import { productAPI } from '../../utils/api';
// // import { INSURANCE_TYPES } from '../../utils/constants';
 
// // export default function ProductManagement() {
// //   const [products, setProducts] = useState([]);
// //   const [loading, setLoading] = useState(true);
// //   const [showForm, setShowForm] = useState(false);
// //   const [editingId, setEditingId] = useState(null);
// //   const [errors, setErrors] = useState({});

// //   const [formData, setFormData] = useState({
// //     name: '',
// //     description: '',
// //     productType: 'HEALTH',
// //     coverageLevel: 'BASIC',
// //     basePrice: '',
// //     minCoverage: '',
// //     maxCoverage: ''
// //   });

// //   useEffect(() => {
// //     const loadProducts = async () => {
// //       try {
// //         const response = await productAPI.getAll();
// //         const data = response.data || [];
// //         console.log(data)
// //         setProducts(data);
// //       } catch (err) {
// //         console.error('Failed to load products:', err);
// //       } finally {
// //         setLoading(false);
// //       }
// //     };
// //     loadProducts();
// //   }, []);

// //   // New Validation Logic
// //   const validate = (name, value, currentData) => {
// //     const newErrors = { ...errors };
// //     const dataToCheck = { ...currentData, [name]: value };

// //     const basePrice = parseFloat(dataToCheck.basePrice);
// //     const min = parseFloat(dataToCheck.minCoverage);
// //     const max = parseFloat(dataToCheck.maxCoverage);
// //     const MIN_COVERAGE_ALLOWED = 1000; // Example business minimum
// //     const MAX_COVERAGE_MULTIPLE = 10; // Max coverage can be up to 10x base price

// //     // Validate Base Price
// //     if (name === 'basePrice' || name === 'minCoverage' || name === 'maxCoverage') {
// //       if (isNaN(basePrice) || basePrice <= 0) {
// //         newErrors.basePrice = 'Base Price must be a positive number';
// //       } else {
// //         delete newErrors.basePrice;
// //       }
// //     }

// //     // Validate Min Coverage
// //     if (name === 'minCoverage' || name === 'basePrice' || name === 'maxCoverage') {
// //       if (isNaN(min) || min < MIN_COVERAGE_ALLOWED) {
// //         newErrors.minCoverage = `Min Coverage must be at least ₹${MIN_COVERAGE_ALLOWED}`;
// //       } else if (!isNaN(max) && min > max) {
// //         newErrors.minCoverage = 'Min Coverage cannot be greater than Max Coverage';
// //       } else {
// //         delete newErrors.minCoverage;
// //       }
// //     }

// //     // Validate Max Coverage
// //     if (name === 'maxCoverage' || name === 'basePrice' || name === 'minCoverage') {
// //       if (isNaN(max) || max <= 0) {
// //         newErrors.maxCoverage = 'Max Coverage must be a positive number';
// //       } else if (!isNaN(min) && max < min) {
// //         newErrors.maxCoverage = 'Max Coverage cannot be less than Min Coverage';
// //       } else if (!isNaN(basePrice) && max > basePrice * MAX_COVERAGE_MULTIPLE) {
// //         newErrors.maxCoverage = `Max Coverage cannot exceed ${MAX_COVERAGE_MULTIPLE}x the Base Price (₹${basePrice * MAX_COVERAGE_MULTIPLE || 0})`;
// //       } else {
// //         delete newErrors.maxCoverage;
// //       }
// //     }

// //     setErrors(newErrors);
// //   };

// //   const handleChange = (e) => {
// //     const { name, value } = e.target;
// //     validate(name, value, formData);
// //     setFormData(prev => ({ ...prev, [name]: value }));
// //   };

// //   const handleSubmit = async (e) => {
// //     e.preventDefault();

// //     if (Object.keys(errors).length > 0) {
// //       alert("Please fix the errors in the form before saving.");
// //       return;
// //     }

// //     try {
// //       const backendFormData = {
// //         name: formData.name,
// //         description: formData.description,
// //         productType: formData.productType.toUpperCase(),
// //         coverageLevel: formData.coverageLevel.toUpperCase(),
// //         basePrice: parseFloat(formData.basePrice) || 0,
// //         minCoverage: parseFloat(formData.minCoverage) || 0,
// //         maxCoverage: parseFloat(formData.maxCoverage) || 0
// //       };

// //       if (editingId) {
// //         await productAPI.update(editingId, backendFormData);
// //         const displayData = {
// //           ...formData,
// //           id: editingId,
// //           basePrice: parseFloat(formData.basePrice),
// //           minCoverage: parseFloat(formData.minCoverage),
// //           maxCoverage: parseFloat(formData.maxCoverage)
// //         };
// //         setProducts(prev => prev.map(p => p.id === editingId ? { ...p, ...displayData } : p));
// //         alert('Product updated successfully!');
// //       } else {
// //         // Create new product
// //         const response = await productAPI.create(backendFormData);
// //         const newProduct = response.data || response;
// //         setProducts(prev => [...prev, { ...backendFormData, id: newProduct.id, ...newProduct }]);
// //         alert('Product created successfully!');
// //       }
// //       resetForm();
// //     } catch (err) {
// //       console.error('Error saving product:', err);
// //       alert('Error saving product: ' + (err.response?.data?.message || err.message));
// //     }
// //   };

// //   const handleEdit = (product) => {
// //     setFormData({
// //       name: product.name,
// //       description: product.description,
// //       productType: (product.type || product.productType || 'HEALTH').toUpperCase(),
// //       coverageLevel: (product.coverage || product.coverageLevel || 'BASIC').toUpperCase(),
// //       basePrice: product.basePrice,
// //       minCoverage: product.minCoverage,
// //       maxCoverage: product.maxCoverage
// //     });
// //     setEditingId(product.id);
// //     setErrors({});
// //     setShowForm(true);
// //   };

// //   const handleDelete = async (productId) => {
// //     if (window.confirm('Are you sure you want to delete this product?')) {
// //       try {
// //         await productAPI.delete(productId);
// //         setProducts(prev => prev.filter(p => p.id !== productId));
// //         alert('Product deleted successfully!');
// //         // Reload products to ensure consistency with backend
// //         const response = await productAPI.getAll();
// //         setProducts(response.data || []);
// //       } catch (err) {
// //         console.error('Error deleting product:', err);
// //         alert('Error deleting product: ' + (err.response?.data?.message || err.message));
// //       }
// //     }
// //   };

// //   const resetForm = () => {
// //     setFormData({ name: '', description: '', productType: 'HEALTH', coverageLevel: 'BASIC', basePrice: '', minCoverage: '', maxCoverage: '' });
// //     setEditingId(null);
// //     setErrors({});
// //     setShowForm(false);
// //   };

// //   return (
// //     <div className="space-y-4 md:space-y-6 px-2 sm:px-4 md:px-0">
// //       <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3 sm:gap-4">
// //         <h1 className="text-xl sm:text-2xl md:text-3xl font-bold">Product Management</h1>
// //         <button
// //           onClick={() => { resetForm(); setShowForm(!showForm); }}
// //           className="btn-primary w-full sm:w-auto"
// //         >
// //           {showForm && !editingId ? 'Cancel' : '+ New Product'}
// //         </button>
// //       </div>

// //       {/* Product Form - shows for both create and edit */}
// //       {showForm && (
// //         <div className="card overflow-x-hidden">
// //           <div className="card-header">
// //             <h2 className="text-lg sm:text-xl font-bold">{editingId ? 'Edit Product' : 'Add New Product'}</h2>
// //           </div>
// //           <div className="card-body">
// //             <form onSubmit={handleSubmit} className="space-y-3 sm:space-y-4">
// //               <div className="form-group">
// //                 <label className="text-sm sm:text-base">Product Name</label>
// //                 <input
// //                   type="text"
// //                   name="name"
// //                   value={formData.name}
// //                   onChange={handleChange}
// //                   className="text-sm sm:text-base"
// //                   required
// //                 />
// //               </div>
// //               <div className="form-group">
// //                 <label className="text-sm sm:text-base">Description</label>
// //                 <textarea
// //                   name="description"
// //                   value={formData.description}
// //                   onChange={handleChange}
// //                   rows="3"
// //                   className="text-sm sm:text-base"
// //                 />
// //               </div>
// //               <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
// //                 <div className="form-group">
// //                   <label className="text-sm sm:text-base">Insurance Type</label>
// //                   <select
// //                     name="productType"
// //                     value={formData.productType}
// //                     onChange={handleChange}
// //                     required
// //                     className="w-full px-3 sm:px-4 py-2 text-sm sm:text-base border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
// //                   >
// //                     <option value="HEALTH">Health Insurance</option>
// //                     <option value="LIFE">Life Insurance</option>
// //                     <option value="MOTOR">Motor Insurance</option>
// //                   </select>
// //                 </div>
// //                 <div className="form-group">
// //                   <label className="text-sm sm:text-base">Coverage Level</label>
// //                   <select
// //                     name="coverageLevel"
// //                     value={formData.coverageLevel}
// //                     onChange={handleChange}
// //                     required
// //                     className="w-full px-3 sm:px-4 py-2 text-sm sm:text-base border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
// //                   >
// //                     <option value="BASIC">Basic</option>
// //                     <option value="STANDARD">Standard</option>
// //                     <option value="PREMIUM">Premium</option>
// //                   </select>
// //                 </div>
// //               </div>
// //               <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3 sm:gap-4">
// //                 <div className="form-group">
// //                   <label className="text-sm sm:text-base">Base Price</label>
// //                   <input
// //                     type="text"
// //                     name="basePrice"
// //                     value={formData.basePrice}
// //                     onChange={handleChange}
// //                     className="text-sm sm:text-base"
// //                     required
// //                   />
// //                 </div>

// //                 <div className="form-group">
// //                   <label className="text-sm sm:text-base">Min Coverage</label>
// //                   <input
// //                     type="text"
// //                     name="minCoverage"
// //                     value={formData.minCoverage}
// //                     onChange={handleChange}
// //                     className={`text-sm sm:text-base ${errors.minCoverage ? "border-red-500" : ""}`}
// //                   />
// //                   {errors.minCoverage && (
// //                     <p className="text-red-500 text-xs mt-1">{errors.minCoverage}</p>
// //                   )}
// //                 </div>

// //                 <div className="form-group">
// //                   <label className="text-sm sm:text-base">Max Coverage</label>
// //                   <input
// //                     type="text"
// //                     name="maxCoverage"
// //                     value={formData.maxCoverage}
// //                     onChange={handleChange}
// //                     className={`text-sm sm:text-base ${errors.maxCoverage ? "border-red-500" : ""}`}
// //                   />
// //                   {errors.maxCoverage && (
// //                     <p className="text-red-500 text-xs mt-1">{errors.maxCoverage}</p>
// //                   )}
// //                 </div>
// //               </div>
// //               <div className="flex flex-col sm:flex-row gap-2 pt-2">
// //                 <button
// //                   type="submit"
// //                   className="btn-success w-full sm:w-auto"
// //                   disabled={Object.keys(errors).length > 0}
// //                   style={{ opacity: Object.keys(errors).length > 0 ? 0.5 : 1 }}
// //                 >
// //                   {editingId ? 'Update Product' : 'Create Product'}
// //                 </button>
// //                 <button type="button" onClick={resetForm} className="btn-secondary w-full sm:w-auto">
// //                   Cancel
// //                 </button>
// //               </div>
// //             </form>
// //           </div>
// //         </div>
// //       )}

// //       {/* Products Display */}
// //       <div className="card overflow-x-hidden">
// //         <div className="card-header">
// //           <h2 className="text-lg sm:text-xl font-bold">Products ({products.length})</h2>
// //         </div>
// //         <div className="card-body p-2 sm:p-4 md:p-6">
// //           {loading ? (
// //             <p className="text-center text-gray-600 text-sm sm:text-base">Loading products...</p>
// //           ) : products.length === 0 ? (
// //             <p className="text-gray-600 text-sm sm:text-base">No products yet.</p>
// //           ) : (
// //             <div className="w-full">
// //               {/* Mobile Card View */}
// //               <div className="sm:hidden space-y-3">
// //                 {products.map(product => (
// //                   <div key={product.id} className="bg-white border border-gray-200 rounded-lg p-3 space-y-2">
// //                     <div className="flex justify-between items-start gap-2">
// //                       <div className="flex-1 min-w-0">
// //                         <h3 className="font-semibold text-sm truncate">{product.name}</h3>
// //                         <p className="text-xs text-gray-500 capitalize">
// //                           {(product.productType || product.type || '').toLowerCase()} • {(product.coverageLevel || product.coverage || '').toLowerCase()}
// //                         </p>
// //                       </div>
// //                       <span className="text-sm font-bold text-blue-600 whitespace-nowrap">₹{product.basePrice}</span>
// //                     </div>
// //                     <div className="grid grid-cols-3 gap-2 text-xs pt-2 border-t">
// //                       <div>
// //                         <p className="text-gray-600">Min</p>
// //                         <p className="font-semibold">₹{product.minCoverage}</p>
// //                       </div>
// //                       <div>
// //                         <p className="text-gray-600">Max</p>
// //                         <p className="font-semibold">₹{product.maxCoverage}</p>
// //                       </div>
// //                       <div className="flex flex-col gap-1">
// //                         <button
// //                           onClick={() => handleEdit(product)}
// //                           className="btn-secondary text-xs py-1"
// //                         >
// //                           Edit
// //                         </button>
// //                         <button
// //                           onClick={() => handleDelete(product.id)}
// //                           className="btn-danger text-xs py-1"
// //                         >
// //                           Delete
// //                         </button>
// //                       </div>
// //                     </div>
// //                   </div>
// //                 ))}
// //               </div>

// //               {/* Desktop Table View */}
// //               <div className="hidden sm:block overflow-x-auto -mx-2 sm:mx-0">
// //                 <table className="w-full text-sm">
// //                   <thead>
// //                     <tr className="border-b bg-gray-50">
// //                       <th className="text-left py-2 px-2">Name</th>
// //                       <th className="text-left py-2 px-2 hidden md:table-cell">Type</th>
// //                       <th className="text-left py-2 px-2 hidden md:table-cell">Coverage</th>
// //                       <th className="text-left py-2 px-2">Base Price</th>
// //                       <th className="text-left py-2 px-2 hidden lg:table-cell">Min Coverage</th>
// //                       <th className="text-left py-2 px-2 hidden lg:table-cell">Max Coverage</th>
// //                       <th className="text-left py-2 px-2">Actions</th>
// //                     </tr>
// //                   </thead>
// //                   <tbody>
// //                     {products.map(product => (
// //                       <tr key={product.id} className="border-b hover:bg-gray-50">
// //                         <td className="py-3 px-2 font-semibold">{product.name}</td>
// //                         <td className="py-3 px-2 hidden md:table-cell text-gray-600 capitalize">
// //                           {(product.productType || product.type || '').toLowerCase()}
// //                         </td>
// //                         <td className="py-3 px-2 hidden md:table-cell text-gray-600 capitalize">
// //                           {(product.coverageLevel || product.coverage || '').toLowerCase()}
// //                         </td>
// //                         <td className="py-3 px-2 font-bold text-blue-600">₹{product.basePrice}</td>
// //                         <td className="py-3 px-2 hidden lg:table-cell">₹{product.minCoverage}</td>
// //                         <td className="py-3 px-2 hidden lg:table-cell">₹{product.maxCoverage}</td>
// //                         <td className="py-3 px-2 flex gap-1">
// //                           <button
// //                             onClick={() => handleEdit(product)}
// //                             className="btn-secondary text-xs py-1 px-2"
// //                           >
// //                             Edit
// //                           </button>
// //                           <button
// //                             onClick={() => handleDelete(product.id)}
// //                             className="btn-danger text-xs py-1 px-2"
// //                           >
// //                             Delete
// //                           </button>
// //                         </td>
// //                       </tr>
// //                     ))}
// //                   </tbody>
// //                 </table>
// //               </div>
// //             </div>
// //           )}
// //         </div>
// //       </div>
// //     </div>
// //   );
// // }

// import React, { useEffect, useState } from 'react';
// import { productAPI } from '../../utils/api';
// import { INSURANCE_TYPES } from '../../utils/constants';
 
// export default function ProductManagement() {
//   const [products, setProducts] = useState([]);
//   const [loading, setLoading] = useState(true);
//   const [showForm, setShowForm] = useState(false);
//   const [editingId, setEditingId] = useState(null);
//   const [errors, setErrors] = useState({});

//   const [formData, setFormData] = useState({
//     name: '',
//     description: '',
//     productType: 'HEALTH',
//     coverageLevel: 'BASIC',
//     basePrice: '',
//     minCoverage: '',
//     maxCoverage: ''
//   });

//   useEffect(() => {
//     const loadProducts = async () => {
//       try {
//         const response = await productAPI.getAll();
//         const data = response.data || [];
//         console.log(data)
//         setProducts(data);
//       } catch (err) {
//         console.error('Failed to load products:', err);
//       } finally {
//         setLoading(false);
//       }
//     };
//     loadProducts();
//   }, []);

//   // New Validation Logic
//   const validate = (name, value, currentData) => {
//     const newErrors = { ...errors };
//     const dataToCheck = { ...currentData, [name]: value };

//     const basePrice = parseFloat(dataToCheck.basePrice);
//     const min = parseFloat(dataToCheck.minCoverage);
//     const max = parseFloat(dataToCheck.maxCoverage);
//     const MIN_COVERAGE_ALLOWED = 1000; // Example business minimum
//     const MAX_COVERAGE_MULTIPLE = 10; // Max coverage can be up to 10x base price

//     // Validate Base Price
//     if (name === 'basePrice' || name === 'minCoverage' || name === 'maxCoverage') {
//       if (isNaN(basePrice) || basePrice <= 0) {
//         newErrors.basePrice = 'Base Price must be a positive number';
//       } else {
//         delete newErrors.basePrice;
//       }
//     }

//     // Validate Min Coverage
//     if (name === 'minCoverage' || name === 'basePrice' || name === 'maxCoverage') {
//       if (isNaN(min) || min < MIN_COVERAGE_ALLOWED) {
//         newErrors.minCoverage = `Min Coverage must be at least ₹${MIN_COVERAGE_ALLOWED}`;
//       } else if (!isNaN(max) && min > max) {
//         newErrors.minCoverage = 'Min Coverage cannot be greater than Max Coverage';
//       } else {
//         delete newErrors.minCoverage;
//       }
//     }

//     // Validate Max Coverage
//     if (name === 'maxCoverage' || name === 'basePrice' || name === 'minCoverage') {
//       if (isNaN(max) || max <= 0) {
//         newErrors.maxCoverage = 'Max Coverage must be a positive number';
//       } else if (!isNaN(min) && max < min) {
//         newErrors.maxCoverage = 'Max Coverage cannot be less than Min Coverage';
//       } else if (!isNaN(basePrice) && max > basePrice * MAX_COVERAGE_MULTIPLE) {
//         newErrors.maxCoverage = `Max Coverage cannot exceed ${MAX_COVERAGE_MULTIPLE}x the Base Price (₹${basePrice * MAX_COVERAGE_MULTIPLE || 0})`;
//       } else {
//         delete newErrors.maxCoverage;
//       }
//     }

//     setErrors(newErrors);
//   };

//   const handleChange = (e) => {
//     const { name, value } = e.target;
//     validate(name, value, formData);
//     setFormData(prev => ({ ...prev, [name]: value }));
//   };

//   const handleSubmit = async (e) => {
//     e.preventDefault();

//     if (Object.keys(errors).length > 0) {
//       alert("Please fix the errors in the form before saving.");
//       return;
//     }

//     try {
//       const backendFormData = {
//         name: formData.name,
//         description: formData.description,
//         productType: formData.productType.toUpperCase(),
//         coverageLevel: formData.coverageLevel.toUpperCase(),
//         basePrice: parseFloat(formData.basePrice) || 0,
//         minCoverage: parseFloat(formData.minCoverage) || 0,
//         maxCoverage: parseFloat(formData.maxCoverage) || 0
//       };

//       if (editingId) {
//         await productAPI.update(editingId, backendFormData);
//         const displayData = {
//           ...formData,
//           id: editingId,
//           basePrice: parseFloat(formData.basePrice),
//           minCoverage: parseFloat(formData.minCoverage),
//           maxCoverage: parseFloat(formData.maxCoverage)
//         };
//         setProducts(prev => prev.map(p => p.id === editingId ? { ...p, ...displayData } : p));
//         alert('Product updated successfully!');
//       }
//       resetForm();
//     } catch (err) {
//       console.error('Error saving product:', err);
//       alert('Error saving product: ' + (err.response?.data?.message || err.message));
//     }
//   };

//   const handleEdit = (product) => {
//     setFormData({
//       name: product.name,
//       description: product.description,
//       productType: (product.type || product.productType || 'HEALTH').toUpperCase(),
//       coverageLevel: (product.coverage || product.coverageLevel || 'BASIC').toUpperCase(),
//       basePrice: product.basePrice,
//       minCoverage: product.minCoverage,
//       maxCoverage: product.maxCoverage
//     });
//     setEditingId(product.id);
//     setErrors({});
//     setShowForm(true);
//   };


//   const resetForm = () => {
//     setFormData({ name: '', description: '', productType: 'HEALTH', coverageLevel: 'BASIC', basePrice: '', minCoverage: '', maxCoverage: '' });
//     setEditingId(null);
//     setErrors({});
//     setShowForm(false);
//   };

//   return (
//     <div className="space-y-4 md:space-y-6 px-2 sm:px-4 md:px-0">
//       <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3 sm:gap-4">
//         <h1 className="text-xl sm:text-2xl md:text-3xl font-bold">Product Management</h1>
//       </div>

//       {/* Product Form - Edit Only */}
//       {showForm && editingId && (
//         <div className="card overflow-x-hidden">
//           <div className="card-header">
//             <h2 className="text-lg sm:text-xl font-bold">Edit Product</h2>
//           </div>
//           <div className="card-body">
//             <form onSubmit={handleSubmit} className="space-y-3 sm:space-y-4">
//               <div className="form-group">
//                 <label className="text-sm sm:text-base">Product Name</label>
//                 <input
//                   type="text"
//                   name="name"
//                   value={formData.name}
//                   onChange={handleChange}
//                   className="text-sm sm:text-base"
//                   required
//                 />
//               </div>
//               <div className="form-group">
//                 <label className="text-sm sm:text-base">Description</label>
//                 <textarea
//                   name="description"
//                   value={formData.description}
//                   onChange={handleChange}
//                   rows="3"
//                   className="text-sm sm:text-base"
//                 />
//               </div>
//               <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
//                 <div className="form-group">
//                   <label className="text-sm sm:text-base">Insurance Type</label>
//                   <select
//                     name="productType"
//                     value={formData.productType}
//                     onChange={handleChange}
//                     required
//                     className="w-full px-3 sm:px-4 py-2 text-sm sm:text-base border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
//                   >
//                     <option value="HEALTH">Health Insurance</option>
//                     <option value="LIFE">Life Insurance</option>
//                     <option value="MOTOR">Motor Insurance</option>
//                   </select>
//                 </div>
//                 <div className="form-group">
//                   <label className="text-sm sm:text-base">Coverage Level</label>
//                   <select
//                     name="coverageLevel"
//                     value={formData.coverageLevel}
//                     onChange={handleChange}
//                     required
//                     className="w-full px-3 sm:px-4 py-2 text-sm sm:text-base border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
//                   >
//                     <option value="BASIC">Basic</option>
//                     <option value="STANDARD">Standard</option>
//                     <option value="PREMIUM">Premium</option>
//                   </select>
//                 </div>
//               </div>
//               <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3 sm:gap-4">
//                 <div className="form-group">
//                   <label className="text-sm sm:text-base">Base Price</label>
//                   <input
//                     type="text"
//                     name="basePrice"
//                     value={formData.basePrice}
//                     onChange={handleChange}
//                     className="text-sm sm:text-base"
//                     required
//                   />
//                 </div>

//                 <div className="form-group">
//                   <label className="text-sm sm:text-base">Min Coverage</label>
//                   <input
//                     type="text"
//                     name="minCoverage"
//                     value={formData.minCoverage}
//                     onChange={handleChange}
//                     className={`text-sm sm:text-base ${errors.minCoverage ? "border-red-500" : ""}`}
//                   />
//                   {errors.minCoverage && (
//                     <p className="text-red-500 text-xs mt-1">{errors.minCoverage}</p>
//                   )}
//                 </div>

//                 <div className="form-group">
//                   <label className="text-sm sm:text-base">Max Coverage</label>
//                   <input
//                     type="text"
//                     name="maxCoverage"
//                     value={formData.maxCoverage}
//                     onChange={handleChange}
//                     className={`text-sm sm:text-base ${errors.maxCoverage ? "border-red-500" : ""}`}
//                   />
//                   {errors.maxCoverage && (
//                     <p className="text-red-500 text-xs mt-1">{errors.maxCoverage}</p>
//                   )}
//                 </div>
//               </div>
//               <div className="flex flex-col sm:flex-row gap-2 pt-2">
//                 <button
//                   type="submit"
//                   className="btn-success w-full sm:w-auto"
//                   disabled={Object.keys(errors).length > 0}
//                   style={{ opacity: Object.keys(errors).length > 0 ? 0.5 : 1 }}
//                 >
//                   Update Product
//                 </button>
//                 <button type="button" onClick={resetForm} className="btn-secondary w-full sm:w-auto">
//                   Cancel
//                 </button>
//               </div>
//             </form>
//           </div>
//         </div>
//       )}

//       {/* Products Display */}
//       <div className="card overflow-x-hidden">
//         <div className="card-header">
//           <h2 className="text-lg sm:text-xl font-bold">Products ({products.length})</h2>
//         </div>
//         <div className="card-body p-2 sm:p-4 md:p-6">
//           {loading ? (
//             <p className="text-center text-gray-600 text-sm sm:text-base">Loading products...</p>
//           ) : products.length === 0 ? (
//             <p className="text-gray-600 text-sm sm:text-base">No products yet.</p>
//           ) : (
//             <div className="w-full">
//               {/* Mobile Card View */}
//               <div className="sm:hidden space-y-3">
//                 {products.map(product => (
//                   <div key={product.id} className="bg-white border border-gray-200 rounded-lg p-3 space-y-2">
//                     <div className="flex justify-between items-start gap-2">
//                       <div className="flex-1 min-w-0">
//                         <h3 className="font-semibold text-sm truncate">{product.name}</h3>
//                         <p className="text-xs text-gray-600 line-clamp-2">{product.description}</p>
//                       </div>
//                       <span className="text-sm font-bold text-blue-600 whitespace-nowrap">₹{product.basePrice}</span>
//                     </div>
//                     <div className="grid grid-cols-3 gap-2 text-xs pt-2 border-t">
//                       <div>
//                         <p className="text-gray-600">Min</p>
//                         <p className="font-semibold">₹{product.minCoverage}</p>
//                       </div>
//                       <div>
//                         <p className="text-gray-600">Max</p>
//                         <p className="font-semibold">₹{product.maxCoverage}</p>
//                       </div>
//                       <div className="flex flex-col gap-1">
//                         <button
//                           onClick={() => handleEdit(product)}
//                           className="btn-secondary text-xs py-1"
//                         >
//                           Edit
//                         </button>
//                       </div>
//                     </div>
//                   </div>
//                 ))}
//               </div>

//               {/* Desktop Table View */}
//               <div className="hidden sm:block overflow-x-auto -mx-2 sm:mx-0">
//                 <table className="w-full text-sm">
//                   <thead>
//                     <tr className="border-b bg-gray-50">
//                       <th className="text-left py-2 px-2">Name</th>
//                       <th className="text-left py-2 px-2 hidden md:table-cell">Description</th>
//                       <th className="text-left py-2 px-2">Base Price</th>
//                       <th className="text-left py-2 px-2 hidden lg:table-cell">Min Coverage</th>
//                       <th className="text-left py-2 px-2 hidden lg:table-cell">Max Coverage</th>
//                       <th className="text-left py-2 px-2">Actions</th>
//                     </tr>
//                   </thead>
//                   <tbody>
//                     {products.map(product => (
//                       <tr key={product.id} className="border-b hover:bg-gray-50">
//                         <td className="py-3 px-2 font-semibold">{product.name}</td>
//                         <td className="py-3 px-2 hidden md:table-cell text-gray-600 max-w-xs truncate">
//                           {product.description}
//                         </td>
//                         <td className="py-3 px-2 font-bold text-blue-600">₹{product.basePrice}</td>
//                         <td className="py-3 px-2 hidden lg:table-cell">₹{product.minCoverage}</td>
//                         <td className="py-3 px-2 hidden lg:table-cell">₹{product.maxCoverage}</td>
//                         <td className="py-3 px-2 flex gap-1">
//                           <button
//                             onClick={() => handleEdit(product)}
//                             className="btn-secondary text-xs py-1 px-2"
//                           >
//                             Edit
//                           </button>
//                         </td>
//                       </tr>
//                     ))}
//                   </tbody>
//                 </table>
//               </div>
//             </div>
//           )}
//         </div>
//       </div>
//     </div>
//   );
// }





import React, { useEffect, useState } from 'react';
import { productAPI } from '../../utils/api';
import { INSURANCE_TYPES } from '../../utils/constants';
 
export default function ProductManagement() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [errors, setErrors] = useState({});

  const [formData, setFormData] = useState({
    name: '',
    description: '',
    productType: 'HEALTH',
    coverageLevel: 'BASIC',
    basePrice: '',
    minCoverage: '',
    maxCoverage: ''
  });

  useEffect(() => {
    const loadProducts = async () => {
      try {
        const response = await productAPI.getAll();
        const data = response.data || [];
        console.log(data)
        setProducts(data);
      } catch (err) {
        console.error('Failed to load products:', err);
      } finally {
        setLoading(false);
      }
    };
    loadProducts();
  }, []);

  // New Validation Logic
  const validate = (name, value, currentData) => {
    const newErrors = { ...errors };
    const dataToCheck = { ...currentData, [name]: value };

    const basePrice = parseFloat(dataToCheck.basePrice);
    const min = parseFloat(dataToCheck.minCoverage);
    const max = parseFloat(dataToCheck.maxCoverage);
    const MIN_COVERAGE_ALLOWED = 1000; // Example business minimum
    const MAX_COVERAGE_MULTIPLE = 10; // Max coverage can be up to 10x base price

    // Validate Base Price
    if (name === 'basePrice' || name === 'minCoverage' || name === 'maxCoverage') {
      if (isNaN(basePrice) || basePrice <= 0) {
        newErrors.basePrice = 'Base Price must be a positive number';
      } else {
        delete newErrors.basePrice;
      }
    }

    // Validate Min Coverage
    if (name === 'minCoverage' || name === 'basePrice' || name === 'maxCoverage') {
      if (isNaN(min) || min < MIN_COVERAGE_ALLOWED) {
        newErrors.minCoverage = `Min Coverage must be at least ₹${MIN_COVERAGE_ALLOWED}`;
      } else if (!isNaN(max) && min > max) {
        newErrors.minCoverage = 'Min Coverage cannot be greater than Max Coverage';
      } else {
        delete newErrors.minCoverage;
      }
    }

    // Validate Max Coverage
    if (name === 'maxCoverage' || name === 'basePrice' || name === 'minCoverage') {
      if (isNaN(max) || max <= 0) {
        newErrors.maxCoverage = 'Max Coverage must be a positive number';
      } else if (!isNaN(min) && max < min) {
        newErrors.maxCoverage = 'Max Coverage cannot be less than Min Coverage';
      } else if (!isNaN(basePrice) && max > basePrice * MAX_COVERAGE_MULTIPLE) {
        newErrors.maxCoverage = `Max Coverage cannot exceed ${MAX_COVERAGE_MULTIPLE}x the Base Price (₹${basePrice * MAX_COVERAGE_MULTIPLE || 0})`;
      } else {
        delete newErrors.maxCoverage;
      }
    }

    setErrors(newErrors);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    validate(name, value, formData);
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (Object.keys(errors).length > 0) {
      alert("Please fix the errors in the form before saving.");
      return;
    }

    try {
      const backendFormData = {
        name: formData.name,
        description: formData.description,
        productType: formData.productType.toUpperCase(),
        coverageLevel: formData.coverageLevel.toUpperCase(),
        basePrice: parseFloat(formData.basePrice) || 0,
        minCoverage: parseFloat(formData.minCoverage) || 0,
        maxCoverage: parseFloat(formData.maxCoverage) || 0
      };

      if (editingId) {
        await productAPI.update(editingId, backendFormData);
        const displayData = {
          ...formData,
          id: editingId,
          basePrice: parseFloat(formData.basePrice),
          minCoverage: parseFloat(formData.minCoverage),
          maxCoverage: parseFloat(formData.maxCoverage)
        };
        setProducts(prev => prev.map(p => p.id === editingId ? { ...p, ...displayData } : p));
        alert('Product updated successfully!');
      }
      resetForm();
    } catch (err) {
      console.error('Error saving product:', err);
      alert('Error saving product: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleEdit = (product) => {
    setFormData({
      name: product.name,
      description: product.description,
      productType: (product.type || product.productType || 'HEALTH').toUpperCase(),
      coverageLevel: (product.coverage || product.coverageLevel || 'BASIC').toUpperCase(),
      basePrice: product.basePrice,
      minCoverage: product.minCoverage,
      maxCoverage: product.maxCoverage
    });
    setEditingId(product.id);
    setErrors({});
    setShowForm(true);
  };


  const resetForm = () => {
    setFormData({ name: '', description: '', productType: 'HEALTH', coverageLevel: 'BASIC', basePrice: '', minCoverage: '', maxCoverage: '' });
    setEditingId(null);
    setErrors({});
    setShowForm(false);
  };

  return (
    <div className="space-y-4 md:space-y-6 px-2 sm:px-4 md:px-0">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3 sm:gap-4">
        <h1 className="text-xl sm:text-2xl md:text-3xl font-bold">Product Management</h1>
      </div>

      {/* Product Form - Edit Only */}
      {showForm && editingId && (
        <div className="card overflow-x-hidden">
          <div className="card-header">
            <h2 className="text-lg sm:text-xl font-bold">Edit Product</h2>
          </div>
          <div className="card-body">
            <form onSubmit={handleSubmit} className="space-y-3 sm:space-y-4">
              <div className="form-group">
                <label className="text-sm sm:text-base">Product Name</label>
                <input
                  type="text"
                  name="name"
                  value={formData.name}
                  onChange={handleChange}
                  className="text-sm sm:text-base"
                  required
                />
              </div>
              <div className="form-group">
                <label className="text-sm sm:text-base">Description</label>
                <textarea
                  name="description"
                  value={formData.description}
                  onChange={handleChange}
                  rows="3"
                  className="text-sm sm:text-base"
                />
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
                <div className="form-group">
                  <label className="text-sm sm:text-base">Insurance Type</label>
                  <select
                    name="productType"
                    value={formData.productType}
                    onChange={handleChange}
                    required
                    className="w-full px-3 sm:px-4 py-2 text-sm sm:text-base border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="HEALTH">Health Insurance</option>
                    <option value="LIFE">Life Insurance</option>
                    <option value="MOTOR">Motor Insurance</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="text-sm sm:text-base">Coverage Level</label>
                  <select
                    name="coverageLevel"
                    value={formData.coverageLevel}
                    onChange={handleChange}
                    required
                    className="w-full px-3 sm:px-4 py-2 text-sm sm:text-base border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="BASIC">Basic</option>
                    <option value="STANDARD">Standard</option>
                    <option value="PREMIUM">Premium</option>
                  </select>
                </div>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3 sm:gap-4">
                <div className="form-group">
                  <label className="text-sm sm:text-base">Base Price</label>
                  <input
                    type="text"
                    name="basePrice"
                    value={formData.basePrice}
                    onChange={handleChange}
                    className="text-sm sm:text-base"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="text-sm sm:text-base">Min Coverage</label>
                  <input
                    type="text"
                    name="minCoverage"
                    value={formData.minCoverage}
                    onChange={handleChange}
                    className={`text-sm sm:text-base ${errors.minCoverage ? "border-red-500" : ""}`}
                  />
                  {errors.minCoverage && (
                    <p className="text-red-500 text-xs mt-1">{errors.minCoverage}</p>
                  )}
                </div>

                <div className="form-group">
                  <label className="text-sm sm:text-base">Max Coverage</label>
                  <input
                    type="text"
                    name="maxCoverage"
                    value={formData.maxCoverage}
                    onChange={handleChange}
                    className={`text-sm sm:text-base ${errors.maxCoverage ? "border-red-500" : ""}`}
                  />
                  {errors.maxCoverage && (
                    <p className="text-red-500 text-xs mt-1">{errors.maxCoverage}</p>
                  )}
                </div>
              </div>
              <div className="flex flex-col sm:flex-row gap-2 pt-2">
                <button
                  type="submit"
                  className="btn-success w-full sm:w-auto"
                  disabled={Object.keys(errors).length > 0}
                  style={{ opacity: Object.keys(errors).length > 0 ? 0.5 : 1 }}
                >
                  Update Product
                </button>
                <button type="button" onClick={resetForm} className="btn-secondary w-full sm:w-auto">
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Products Display */}
      <div className="card overflow-x-hidden">
        <div className="card-header">
          <h2 className="text-lg sm:text-xl font-bold">Products ({products.length})</h2>
        </div>
        <div className="card-body p-2 sm:p-4 md:p-6">
          {loading ? (
            <p className="text-center text-gray-600 text-sm sm:text-base">Loading products...</p>
          ) : products.length === 0 ? (
            <p className="text-gray-600 text-sm sm:text-base">No products yet.</p>
          ) : (
            <div className="w-full">
              {/* Mobile Card View */}
              <div className="sm:hidden space-y-3">
                {products.map(product => (
                  <div key={product.id} className="bg-white border border-gray-200 rounded-lg p-3 space-y-2">
                    <div className="flex justify-between items-start gap-2">
                      <div className="flex-1 min-w-0">
                        <h3 className="font-semibold text-sm truncate">{product.name}</h3>
                        <p className="text-xs text-gray-600 line-clamp-2">{product.description}</p>
                      </div>
                      <span className="text-sm font-bold text-blue-600 whitespace-nowrap">₹{product.basePrice}</span>
                    </div>
                    <div className="grid grid-cols-3 gap-2 text-xs pt-2 border-t">
                      <div>
                        <p className="text-gray-600">Min</p>
                        <p className="font-semibold">₹{product.minCoverage}</p>
                      </div>
                      <div>
                        <p className="text-gray-600">Max</p>
                        <p className="font-semibold">₹{product.maxCoverage}</p>
                      </div>
                      <div className="flex flex-col gap-1">
                        <button
                          onClick={() => handleEdit(product)}
                          className="btn-secondary text-xs py-1"
                        >
                          Edit
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              {/* Desktop Table View */}
              <div className="hidden sm:block overflow-x-auto -mx-2 sm:mx-0">
                <table className="w-full text-sm">
                  <thead>
                    <tr className="border-b bg-gray-50">
                      <th className="text-left py-2 px-2">Name</th>
                      <th className="text-left py-2 px-2 hidden md:table-cell">Description</th>
                      <th className="text-left py-2 px-2">Base Price</th>
                      <th className="text-left py-2 px-2 hidden lg:table-cell">Min Coverage</th>
                      <th className="text-left py-2 px-2 hidden lg:table-cell">Max Coverage</th>
                      <th className="text-left py-2 px-2">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {products.map(product => (
                      <tr key={product.id} className="border-b hover:bg-gray-50">
                        <td className="py-3 px-2 font-semibold">{product.name}</td>
                        <td className="py-3 px-2 hidden md:table-cell text-gray-600 max-w-xs truncate">
                          {product.description}
                        </td>
                        <td className="py-3 px-2 font-bold text-blue-600">₹{product.basePrice}</td>
                        <td className="py-3 px-2 hidden lg:table-cell">₹{product.minCoverage}</td>
                        <td className="py-3 px-2 hidden lg:table-cell">₹{product.maxCoverage}</td>
                        <td className="py-3 px-2 flex gap-1">
                          <button
                            onClick={() => handleEdit(product)}
                            className="btn-secondary text-xs py-1 px-2"
                          >
                            Edit
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
