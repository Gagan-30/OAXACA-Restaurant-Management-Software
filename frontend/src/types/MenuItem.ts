export interface MenuItem {
    id: string;
    name: string;
    price: number;
    bulkCostPrice: number;
    quantityPerBulk: number;
    sellingPrice: number;
    quantity: number;
    lowStockThreshold?: number;
    unitCostPrice?: number;
    profitMargin?: number;
    available: boolean;
    vegetarian?: boolean;
    halal?: boolean;
    glutenFree?: boolean;
    dairyFree?: boolean;
    ingredients: string[];
    extraIngredients: string[];
    category: 'Appetizers' | 'Main Course' | 'Side' | 'Beverage' | 'Dessert';
    allergens: string[];
    calories?: number;
    imageUrl?: string;
    estimatedCookingTime: number;
    totalProfitRealized?: number;
    totalQuantitySold?: number;
}