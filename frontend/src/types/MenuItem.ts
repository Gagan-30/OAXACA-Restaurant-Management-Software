export interface MenuItem {
    id: string;
    name: string;
    price: number;
    bulkCostPrice: number;
    quantityPerBulkPurchase: number;
    available: boolean;
    vegetarian?: boolean;
    ingredients: string[];
    extraIngredients: string[];
    category: 'Appetizers' | 'Main Course' | 'Side' | 'Beverage' | 'Dessert';
    allergens: string[];
    calories?: number;
    imageUrl?: string;
}