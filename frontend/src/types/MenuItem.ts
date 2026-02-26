export interface MenuItem {
    id: string;
    name: string;
    price: number;
    available: boolean;
    description: string;
    category: 'Appetizers' | 'Main Course' | 'Side' | 'Beverage' | 'Dessert';
    allergens: string[];
    calories?: number;
}