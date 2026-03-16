export interface MenuItem {
    id: string;
    name: string;
    price: number;
    bulkCostPrice: number;
    quantityPerBulk: number;
    sellingPrice: number;
    unitCostPrice?: number;
    profitMargin?: number;
    available: boolean;
    vegetarian?: boolean;
    ingredients: string[];
    extraIngredients: string[];
    category: 'Appetizers' | 'Main Course' | 'Side' | 'Beverage' | 'Dessert';
    allergens: string[];
    calories?: number;
    imageUrl?: string;
}